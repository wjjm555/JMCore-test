import json
import sys
import os
import threading
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

import Test

# 接口方法名 -> 客户端回传给 Android 的值（JSON 文本）
CALLBACK_RESPONSES = {
    "onTest3": json.dumps("from-py"),
    "onTest4": "888",
    "onTest5": json.dumps("from-py"),
    "onTest6": "true",
    "onTest7": "2.5",
    "onTest8": "123",
    "onTest9": "1.5",
    "onTest10": "7",
    "onTest11": "9",
    "onTest12": json.dumps("c"),
    "onTest13": json.dumps({"id": 888}),
}

# test27 预置返回值（returnExist=true 链路）
PRESET_RETURNS = {
    "onTest5": json.dumps("pre"),
    "onTest6": "true",
    "onTest7": "2.5",
    "onTest8": "123",
    "onTest9": "1.5",
    "onTest10": "7",
    "onTest11": "9",
    "onTest12": json.dumps("c"),
    "onTest13": json.dumps({"id": 888}),
}


class TestCoverageCallback(Test.TestCallBack):

    def __init__(self):
        self.lock = threading.Lock()
        self.cond = threading.Condition(self.lock)
        self.results = {}   # messageId -> (kind, data)
        self.errors = {}    # messageId -> (code, msg)
        self.callbacks = []  # list of (callbackId, callbackName, callbackArgs)

    def _store(self, messageId, kind, data):
        with self.cond:
            self.results[messageId] = (kind, data)
            self.cond.notify_all()

    def on_get_all_class_success(self, messageId, classList):
        self._store(messageId, 'class', classList)

    def on_get_class_constructor_success(self, messageId, constructorList):
        self._store(messageId, 'constructor', constructorList)

    def on_get_class_method_success(self, messageId, methodList):
        self._store(messageId, 'method', methodList)

    def on_execute_init_success(self, messageId, objectId):
        self._store(messageId, 'init', objectId)

    def on_execute_method_success(self, messageId, returnData):
        self._store(messageId, 'exec', returnData)

    def on_callback_success(self, messageId, callbackId, callbackName, callbackArgs):
        with self.cond:
            self.callbacks.append((callbackId, callbackName, callbackArgs))
            self.cond.notify_all()

    def on_callback_return_success(self, messageId, callbackId):
        self._store(messageId, 'callback_return', callbackId)

    def on_message_error(self, messageId, responseCode, responseMsg):
        with self.cond:
            self.errors[messageId] = (responseCode, responseMsg)
            self.cond.notify_all()

    def wait_response(self, messageId, timeout=20):
        deadline = time.time() + timeout
        with self.cond:
            while messageId not in self.results and messageId not in self.errors:
                remaining = deadline - time.time()
                if remaining <= 0:
                    return None
                self.cond.wait(remaining)
            if messageId in self.errors:
                return ('error',) + self.errors[messageId]
            return self.results[messageId]

    def callback_count(self):
        with self.lock:
            return len(self.callbacks)

    def wait_callbacks(self, since, count, timeout=20):
        deadline = time.time() + timeout
        with self.cond:
            while len(self.callbacks) < since + count:
                remaining = deadline - time.time()
                if remaining <= 0:
                    return None
                self.cond.wait(remaining)
            return list(self.callbacks[since:since + count])


class CoverageRunner:

    def __init__(self, host, port):
        self.passed = 0
        self.failed = []
        self.connected = threading.Event()
        self.cb = TestCoverageCallback()
        self.manager = Test.TestManager(self.on_connect, port, host)
        self.manager.set_test_callback(self.cb)

    def on_connect(self, address, connected):
        if connected:
            self.connected.set()

    def check(self, name, condition, detail=""):
        if condition:
            self.passed += 1
            print(f"[PASS] {name}" + (f" | {detail}" if detail else ""))
        else:
            self.failed.append(name)
            print(f"[FAIL] {name}" + (f" | {detail}" if detail else ""))

    def find_class(self, class_list, sdk_name):
        for item in class_list:
            if item.sdkName == sdk_name:
                return item
        return None

    def find_method(self, method_list, name, param_count=None, param_type=None):
        matches = []
        for m in method_list:
            if m.name != name:
                continue
            if param_count is not None and len(m.paramWrappers) != param_count:
                continue
            if param_type is not None:
                if not m.paramWrappers or param_type not in m.paramWrappers[0].type:
                    continue
            matches.append(m)
        return matches

    def find_constructor(self, constructor_list, name=None, param_count=None):
        for c in constructor_list:
            if name is not None and c.name != name:
                continue
            if param_count is not None and len(c.paramWrappers) != param_count:
                continue
            return c
        return None

    def exec_and_wait(self, method_id, params):
        mid = self.manager.execute_method(method_id, params)
        return mid, self.cb.wait_response(mid)

    def respond_callbacks(self, callbacks):
        for callback_id, callback_name, callback_args in callbacks:
            if callback_name in CALLBACK_RESPONSES:
                self.manager.execute_callback_return(callback_id, CALLBACK_RESPONSES[callback_name])

    def run(self):
        self.manager.connect()
        if not self.connected.wait(10):
            print("[FAIL] connect to device")
            return 1
        print("[PASS] connected")

        # 等待 Android 端类扫描完成
        class_list = None
        demo_id, all_method_id = None, None
        for attempt in range(20):
            mid = self.manager.get_all_testable_class()
            r = self.cb.wait_response(mid)
            if r and r[0] == 'class':
                class_list = r[1]
                break
            time.sleep(1)
        if class_list is None:
            self.check("get_all_testable_class", False, "scan timeout")
            return 1
        self.check("get_all_testable_class", len(class_list) >= 2, f"{len(class_list)} classes")

        demo = self.find_class(class_list, "DemoTestSDK")
        self.check("class DemoTestSDK found", demo is not None)
        all_method = self.find_class(class_list, "DemoAllMethodTest")
        self.check("class DemoAllMethodTest found", all_method is not None)
        if demo is None or all_method is None:
            return 1
        demo_id, all_method_id = demo.id, all_method.id

        # ---------- 构造方法 ----------
        mid = self.manager.get_testable_constructor_by_class(demo_id)
        r = self.cb.wait_response(mid)
        constructors = r[1] if r and r[0] == 'constructor' else []
        self.check("get constructors of DemoTestSDK", r is not None and r[0] == 'constructor'
                   and len(constructors) == 4, f"{len(constructors)} constructors (expect 4)")

        # 带参构造 (int, String) 作为首次初始化，验证构造参数绑定；Android 端构造器 name 为全限定类名，按参数个数匹配
        ctor_2 = self.find_constructor(constructors, param_count=2)
        self.check("constructor (int,String)", ctor_2 is not None)
        if ctor_2:
            mid = self.manager.execute_init(ctor_2.id, ["10086", json.dumps("init-param")])
            r = self.cb.wait_response(mid)
            self.check("init by (int,String)", r is not None and r[0] == 'init' and r[1] == demo_id, str(r))

        # 已初始化后再次 init（含静态初始化方法）应返回 Existed（原版实现复用 NotExist 码 -1000）
        static_init = self.find_constructor(constructors, name="getInstance")
        self.check("static init method getInstance", static_init is not None)
        if static_init:
            mid = self.manager.execute_init(static_init.id, [])
            r = self.cb.wait_response(mid)
            self.check("re-init by static getInstance -> Existed(-1000)", r is not None and r[0] == 'error' and r[1] == -1000, str(r))

        # 重复初始化 -> Existed（原版实现复用 NotExist 码 -1000）
        if ctor_2:
            mid = self.manager.execute_init(ctor_2.id, ["1", json.dumps("x")])
            r = self.cb.wait_response(mid)
            self.check("duplicate init -> Existed(-1000)", r is not None and r[0] == 'error' and r[1] == -1000, str(r))

        # ---------- 方法列表 ----------
        mid = self.manager.get_testable_methods_by_class(demo_id)
        r = self.cb.wait_response(mid)
        methods = r[1] if r and r[0] == 'method' else []
        self.check("get methods of DemoTestSDK", r is not None and r[0] == 'method' and len(methods) >= 20,
                   f"{len(methods)} methods")

        def method(name, param_count=None, param_type=None):
            matches = self.find_method(methods, name, param_count, param_type)
            return matches[0] if matches else None

        def exec_check(m, params, expected, name=None):
            if m is None:
                self.check(name, False, "method not found")
                return
            mid, r = self.exec_and_wait(m.id, params)
            ok = r is not None and r[0] == 'exec' and r[1] == expected
            self.check(name or m.name, ok, f"got {r!r} expect {expected!r}")

        # ---------- 返回类型与参数类型 ----------
        exec_check(method("test1"), [], None, "void return (test1)")
        exec_check(method("test2"), [], 10010, "int return (test2)")
        exec_check(method("test3"), [], "10086", "String return (test3)")
        exec_check(method("test4"), ["1"], 101, "Integer param/return (test4)")
        exec_check(method("test5"), [json.dumps("py")], "py-HAHAHA", "String param/return (test5)")

        m6 = method("test6")
        if m6:
            mid, r = self.exec_and_wait(m6.id, [json.dumps({"name": "child", "id": 189, "data": [1.0, 2.0]})])
            ok = r is not None and r[0] == 'exec' and isinstance(r[1], dict) and 'id' in r[1]
            self.check("object param/return (test6)", ok, str(r))

        exec_check(method("test16"), [json.dumps(True)], True, "boolean param/return (test16)")
        exec_check(method("test17"), ["3.5", "99"], 102.5, "double+long params (test17)")
        exec_check(method("test18"), ["1.5"], 3.0, "float param/return (test18)")
        exec_check(method("test19"), [json.dumps(["a", "b"])], ["a", "b"], "String[] param/return (test19)")
        exec_check(method("test20"), [json.dumps(["x", "y"])], "x,y", "List param (test20)")
        exec_check(method("test21"), [json.dumps({"k": "v"})], "{k=v}", "Map param (test21)")
        exec_check(method("test22"), ["7", "9", json.dumps("c")], None, "byte/short/char params (test22)")
        exec_check(method("test23"), [], 1234567890123, "long return (test23)")

        m24 = method("test24")
        if m24:
            mid, r = self.exec_and_wait(m24.id, [])
            ok = r is not None and r[0] == 'error' and r[1] == -1 and "test24" in str(r[2])
            self.check("exception -> Error(-1) (test24)", ok, str(r))

        m25 = method("test25")
        if m25:
            mid, r = self.exec_and_wait(m25.id, [""])
            ok = r is not None and r[0] == 'exec' and isinstance(r[1], str) and r[1].startswith("android")
            self.check("unableDeliver Context param injected (test25)", ok, str(r))

        exec_check(method("test26", param_type="int"), ["5"], 6, "overload int (test26)")
        exec_check(method("test26", param_type="String"), [json.dumps("s")], "s-overload", "overload String (test26)")

        # ---------- 接口回调：客户端回传链路（returnExist=false） ----------
        m27 = method("test27")
        if m27:
            # 链式回调：demo 每调一个接口方法就 park 等回传，必须逐个响应
            before = self.cb.callback_count()
            mid = self.manager.execute_method(m27.id, [json.dumps({})])
            names = []
            got_all = True
            for i in range(9):
                callbacks = self.cb.wait_callbacks(before + i, 1)
                if callbacks is None:
                    got_all = False
                    break
                names.append(callbacks[0][1])
                self.respond_callbacks(callbacks)
            if got_all:
                self.check("test27 callback names", names == ["onTest6", "onTest7", "onTest8", "onTest9",
                                                              "onTest10", "onTest11", "onTest12", "onTest13", "onTest5"], str(names))
            else:
                self.check("test27 callbacks received", False, f"got {names}")
            r = self.cb.wait_response(mid)
            expected = "b=true,d=2.5,l=123,f=1.5,by=7,s=9,c=c,o=TestClass{id=888},s5=from-py"
            ok = r is not None and r[0] == 'exec' and r[1] == expected
            self.check("callback chain with returns (test27)", ok, f"got {r!r} expect {expected!r}")

            # 预置返回值链路（returnExist=true，不 park）
            before = self.cb.callback_count()
            mid = self.manager.execute_method(m27.id, [json.dumps(PRESET_RETURNS)])
            callbacks = self.cb.wait_callbacks(before, 9)
            self.check("test27 preset callbacks still notified", callbacks is not None)
            r = self.cb.wait_response(mid)
            expected = "b=true,d=2.5,l=123,f=1.5,by=7,s=9,c=c,o=TestClass{id=888},s5=pre"
            ok = r is not None and r[0] == 'exec' and r[1] == expected
            self.check("preset returns (test27)", ok, f"got {r!r} expect {expected!r}")

        # ---------- 接口回调：void 回调（异步线程） ----------
        m8 = method("test8")
        if m8:
            before = self.cb.callback_count()
            mid, r = self.exec_and_wait(m8.id, [json.dumps({})])
            ok = r is not None and r[0] == 'exec' and r[1] is None
            self.check("void + async void callbacks (test8)", ok, str(r))
            callbacks = self.cb.wait_callbacks(before, 2)
            if callbacks:
                names = [c[1] for c in callbacks]
                self.check("test8 callback names", names == ["onTest1", "onTest2"], str(names))
                if len(callbacks) == 2:
                    args2 = callbacks[1][2]
                    self.check("test8 onTest2 args", len(args2) == 3 and args2[0] == 100
                               and args2[1] == "WuHaHa" and isinstance(args2[2], dict), str(args2))
            else:
                self.check("test8 callbacks", False, "timeout")

        # ---------- 接口回调：String 返回（异步线程，回传后 logcat 可见） ----------
        m9 = method("test9")
        if m9:
            before = self.cb.callback_count()
            mid, r = self.exec_and_wait(m9.id, [json.dumps({})])
            ok = r is not None and r[0] == 'exec' and r[1] == 9
            self.check("int return + async String callback (test9)", ok, str(r))
            callbacks = self.cb.wait_callbacks(before, 1)
            if callbacks:
                self.check("test9 onTest3 args object", isinstance(callbacks[0][2][0], dict)
                           and callbacks[0][2][0].get("name") == "This is onTest3", str(callbacks[0]))
                self.respond_callbacks(callbacks)
            else:
                self.check("test9 callback", False, "timeout")

        # ---------- 接口回调：int 返回（多参数：String + 接口） ----------
        m10 = method("test10")
        if m10:
            before = self.cb.callback_count()
            mid, r = self.exec_and_wait(m10.id, [json.dumps("str10"), json.dumps({})])
            ok = r is not None and r[0] == 'exec' and r[1] == "test10:str10"
            self.check("String+interface params, int callback (test10)", ok, str(r))
            callbacks = self.cb.wait_callbacks(before, 1)
            if callbacks:
                self.check("test10 onTest4 args", callbacks[0][2] == [5], str(callbacks[0]))
                self.respond_callbacks(callbacks)
            else:
                self.check("test10 callback", False, "timeout")

        # ---------- 接口 + 对象参数 ----------
        exec_check(method("test11"), [json.dumps({}), json.dumps({"id": 189})], 11, "interface+object params (test11)")

        # ---------- unableDeliver 返回 ----------
        m12 = method("test12")
        if m12:
            mid, r = self.exec_and_wait(m12.id, [])
            ok = r is not None and r[0] == 'exec' and isinstance(r[1], str) and r[1]
            self.check("unableDeliver Context return objectId (test12)", ok, str(r))

        m13 = method("test13")
        if m13:
            mid, r = self.exec_and_wait(m13.id, [])
            ok = r is not None and r[0] == 'exec' and isinstance(r[1], str) and r[1]
            self.check("known-type Context return objectId (test13)", ok, str(r))

        m14 = method("test14")
        test14_object_id = None
        if m14:
            mid, r = self.exec_and_wait(m14.id, [])
            ok = r is not None and r[0] == 'exec' and isinstance(r[1], str) and r[1]
            self.check("unableDeliver object return objectId (test14)", ok, str(r))
            if ok:
                test14_object_id = r[1]

        # ---------- mainThread + unableDeliver 对象引用 ----------
        m15 = method("test15")
        if m15 and test14_object_id:
            mid, r = self.exec_and_wait(m15.id, [test14_object_id])
            ok = r is not None and r[0] == 'exec' and r[1] is None
            self.check("mainThread + unableDeliver object ref (test15)", ok, str(r))

        m28 = method("test28")
        if m28:
            mid, r = self.exec_and_wait(m28.id, [])
            ok = r is not None and r[0] == 'exec' and r[1] == "main"
            self.check("mainThread method return (test28)", ok, f"thread={r!r}")

        # ---------- allMethodTestAble 类 ----------
        mid = self.manager.get_testable_constructor_by_class(all_method_id)
        r = self.cb.wait_response(mid)
        am_ctors = r[1] if r and r[0] == 'constructor' else []
        am_ctor = self.find_constructor(am_ctors, param_count=0)
        self.check("allMethodTestAble constructor", am_ctor is not None)
        if am_ctor:
            mid = self.manager.execute_init(am_ctor.id, [])
            r = self.cb.wait_response(mid)
            self.check("allMethodTestAble init", r is not None and r[0] == 'init', str(r))

        mid = self.manager.get_testable_methods_by_class(all_method_id)
        r = self.cb.wait_response(mid)
        am_methods = r[1] if r and r[0] == 'method' else []
        self.check("allMethodTestAble methods", len(am_methods) == 2, f"{len(am_methods)} methods")
        am_add = self.find_method(am_methods, "add")[0] if self.find_method(am_methods, "add") else None
        am_echo = self.find_method(am_methods, "echo")[0] if self.find_method(am_methods, "echo") else None
        if am_add:
            mid, r = self.exec_and_wait(am_add.id, ["3", "4"])
            self.check("allMethodTestAble add(3,4)=7", r is not None and r[0] == 'exec' and r[1] == 7, str(r))
        if am_echo:
            mid, r = self.exec_and_wait(am_echo.id, [json.dumps("hi")])
            self.check("allMethodTestAble echo", r is not None and r[0] == 'exec' and r[1] == "hi", str(r))

        # ---------- 动态注册类（无 @TestAbleClass 注解，App 启动时 addTestableClass 注册） ----------
        dynamic = self.find_class(class_list, "DemoDynamicSDK")
        self.check("dynamic class DemoDynamicSDK found", dynamic is not None)
        if dynamic:
            mid = self.manager.get_testable_constructor_by_class(dynamic.id)
            r = self.cb.wait_response(mid)
            dyn_ctors = r[1] if r and r[0] == 'constructor' else []
            self.check("dynamic constructors (2 public)", len(dyn_ctors) == 2, f"{len(dyn_ctors)} constructors")
            dyn_ctor_0 = self.find_constructor(dyn_ctors, param_count=0)
            dyn_ctor_2 = self.find_constructor(dyn_ctors, param_count=2)
            self.check("dynamic no-arg + (int,String) constructors",
                       dyn_ctor_0 is not None and dyn_ctor_2 is not None)
            if dyn_ctor_2:
                mid = self.manager.execute_init(dyn_ctor_2.id, ["42", json.dumps("dyn")])
                r = self.cb.wait_response(mid)
                self.check("dynamic init by (int,String)", r is not None and r[0] == 'init' and r[1] == dynamic.id, str(r))

            mid = self.manager.get_testable_methods_by_class(dynamic.id)
            r = self.cb.wait_response(mid)
            dyn_methods = r[1] if r and r[0] == 'method' else []
            self.check("dynamic methods (2)", len(dyn_methods) == 2, f"{len(dyn_methods)} methods")
            dyn_test1 = self.find_method(dyn_methods, "dynamicTest1", param_count=1)[0] \
                if self.find_method(dyn_methods, "dynamicTest1") else None
            dyn_test2 = self.find_method(dyn_methods, "dynamicTest2", param_count=2)[0] \
                if self.find_method(dyn_methods, "dynamicTest2") else None
            if dyn_test1:
                mid, r = self.exec_and_wait(dyn_test1.id, [json.dumps("hi")])
                self.check("dynamic dynamicTest1", r is not None and r[0] == 'exec' and r[1] == "hi-DYNAMIC", str(r))
            if dyn_test2:
                mid, r = self.exec_and_wait(dyn_test2.id, ["6", "7"])
                self.check("dynamic dynamicTest2", r is not None and r[0] == 'exec' and r[1] == 42, str(r))

        # ---------- 错误路径 ----------
        mid = self.manager.get_testable_methods_by_class("nonexistent-class")
        r = self.cb.wait_response(mid)
        self.check("unknown classId -> NotExist(-1000)", r is not None and r[0] == 'error' and r[1] == -1000, str(r))

        mid, r = self.exec_and_wait("nonexistent-method", [])
        self.check("unknown methodId -> NotExist(-1000)", r is not None and r[0] == 'error' and r[1] == -1000, str(r))

        mid = self.manager.execute_init("nonexistent-ctor", [])
        r = self.cb.wait_response(mid)
        self.check("unknown ctorId -> NotExist(-1000)", r is not None and r[0] == 'error' and r[1] == -1000, str(r))

        if m6:
            mid = self.manager.execute_method(m6.id, "not-a-json-array")
            r = self.cb.wait_response(mid)
            self.check("bad paramsJson -> ParamError(-1000)", r is not None and r[0] == 'error' and r[1] == -1000, str(r))

        self.manager.disconnect()

        print()
        print(f"RESULT: {self.passed} passed, {len(self.failed)} failed")
        if self.failed:
            for name in self.failed:
                print(f"  FAILED: {name}")
        return 0 if not self.failed else 1


if __name__ == "__main__":
    host = sys.argv[1] if len(sys.argv) > 1 else "127.0.0.1"
    port = int(sys.argv[2]) if len(sys.argv) > 2 else 6789
    sys.exit(CoverageRunner(host, port).run())
