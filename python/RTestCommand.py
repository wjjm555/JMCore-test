import RTest
import sys
import shlex
from typing import List, Dict, Any


class RTestCallBackImp(RTest.RTestCallBack):

    def __init__(self):
        self.callbacks: List[RTest.RTestCallBack] = []  # 存储所有回调对象的列表

    def add_callback(self, callback: RTest.RTestCallBack):
        """添加回调对象"""
        if callback not in self.callbacks:
            self.callbacks.append(callback)

    def remove_callback(self, callback: RTest.RTestCallBack):
        """移除回调对象"""
        if callback in self.callbacks:
            self.callbacks.remove(callback)

    def on_get_all_class_success(self, messageId, classList):
        print(f"\n获取所有可测试的类成功:messageId = {messageId}")
        for item in classList:
            print(f'\t classId = {item.id} , SdkName = {item.sdkName}')

        for callback in self.callbacks:
            try:
                callback.on_get_all_class_success(messageId, classList)
            except Exception as e:
                print()
                # print(f"回调执行错误: {e}")

    def on_get_class_constructor_success(self, messageId, constructorList):
        print(f"\n获取指定类的所有初始化方法成功 : messageId = {messageId}")
        for item in constructorList:
            print(f'\tconstructorId = {item.id} , Name = {item.name}')
            for paramItem in item.paramWrappers:
                print(f'\t\tParam type = {paramItem.type} , Name : {paramItem.name} , IsInterface = {paramItem.isInterface} , UnableDeliver = {paramItem.unableDeliver}')

        for callback in self.callbacks:
            try:
                callback.on_get_class_constructor_success(messageId, constructorList)
            except Exception as e:
                print()
                # print(f"回调执行错误: {e}")

    def on_get_class_method_success(self, messageId, methodList):
        print(f"\n获取指定类所有的可测试方法成功 : messageId = {messageId}")
        for item in methodList:
            print(f'\t methodId = {item.id} , Name = {item.name}')
            for paramItem in item.paramWrappers:
                print(f'\t\tParam type = {paramItem.type} , Name : {paramItem.name} , IsInterface = {paramItem.isInterface} , UnableDeliver = {paramItem.unableDeliver}')

        for callback in self.callbacks:
            try:
                callback.on_get_class_method_success(messageId, methodList)
            except Exception as e:
                print()
                # print(f"回调执行错误: {e}")

    def on_execute_init_success(self, messageId, objectId):
        print(f"\n执行指定类的初始化方法成功 : messageId = {messageId} , objectId = {objectId}")

        for callback in self.callbacks:
            try:
                callback.on_execute_init_success(messageId, objectId)
            except Exception as e:
                print()
                # print(f"回调执行错误: {e}")

    def on_execute_method_success(self, messageId, messageData):
        print(f"\n执行指定可测试方法成功 : messageId = {messageId} , returnValue = {messageData}")
        for callback in self.callbacks:
            try:
                callback.on_execute_method_success(messageId, messageData)
            except Exception as e:
                print()
                # print(f"回调执行错误: {e}")

    def on_callback_return_success(self, messageId, messageData):
        print(f"\n提供指定可回调函数返回值成功 : messageId = {messageId} , callbackId = {messageData}")
        for callback in self.callbacks:
            try:
                callback.on_callback_return_success(messageId, messageData)
            except Exception as e:
                print()
                # print(f"回调执行错误: {e}")

    def on_callback_success(self, messageId, callbackId1, callbackName, callbackArgs):
        print(f"\n回调函数返回成功 : messageId = {messageId} , callbackId = {callbackId1} , callbackName = {callbackName} , callbackArgs = {callbackArgs}")
        for callback in self.callbacks:
            try:
                callback.on_callback_success(messageId, callbackId1, callbackName, callbackArgs)
            except Exception as e:
                print()
                # print(f"回调执行错误: {e}")

    def on_message_error(self, messageId, responseCode, responseMsg):
        print(f"\n调用错误 : messageId = {messageId} , responseCode = {responseCode} , responseMsg = {responseMsg}")
        for callback in self.callbacks:
            try:
                callback.on_message_error(messageId, responseCode, responseMsg)
            except Exception as e:
                print()
                # print(f"回调执行错误: {e}")


class CommandProcessor:
    def __init__(self):
        self.commands = {
            'help': self.show_help,
            'exit': self.exit_app,
            'connect': self.rtest_connect,
            'disconnect': self.rtest_disconnect,
            'class': self.rtest_get_class,
            'init': self.rtest_get_constructor,
            'method': self.rtest_get_method,
            'create': self.rtest_execute_init,
            'execute': self.rtest_execute_method,
            'return': self.rtest_execute_return,
            'into': self.rtest_execute_into
        }
        self.rtest = None
        self.rtest_callback = None

    def connect_callback(self, address, connected):
        print(f"Connect={connected},IP={address}")
        if not connected:
            self.rtest_disconnect()

    def process_command(self, input_str):
        """处理用户输入的命令"""

        # 只处理非空命令
        if not input_str.strip():
            return

        parts = shlex.split(input_str)
        if not parts:
            return

        cmd = parts[0].lower()
        args = parts[1:] if len(parts) > 1 else None

        # if args:
        #     for arg in args:
        #         print(f"arg={arg}  + type:{type(arg)} + len:{len(arg)}")

        if cmd in self.commands:
            self.commands[cmd](args)
        else:
            print(f"未知命令: {cmd}")
            print("输入 'help' 查看可用命令")

    def show_help(self, args=None):
        """显示帮助信息"""
        print("可用命令:")
        for cmd in self.commands:
            print(f"  {cmd} - {self.commands[cmd].__doc__}")

    def exit_app(self, args=None):
        """退出程序"""
        if self.rtest:
            self.rtest.disconnect()
        self.rtest = None
        self.rtest_callback = None
        print("感谢使用，再见！")
        sys.exit(0)

    def rtest_disconnect(self, args=None):
        """断连车机"""
        if self.rtest:
            self.rtest.disconnect()
        self.rtest = None
        self.rtest_callback = None

    def rtest_connect(self, args=None):
        """连接车机 参数：Port (作为服务端) Port IP (作为客户端) """
        if self.rtest:
            print("测试框架已连接")
            return

        if not args or len(args) <= 0 or len(args) > 2:
            print("用法: connect 6789 (as Server)or connect 6789 192.168.1.1 (as Client)")
            return

        if len(args) == 1:
            self.rtest = RTest.RTestManager(self.connect_callback, int(args[0]))

        if len(args) == 2:
            self.rtest = RTest.RTestManager(self.connect_callback, int(args[0]), args[1])

        self.rtest_callback = RTestCallBackImp()
        self.rtest.set_rtest_callback(self.rtest_callback)
        self.rtest.connect()

    def rtest_get_class(self, args=None):
        """获取所有可测试的类"""
        if not self.rtest:
            print("测试框架未连接，请调用 connect")
            return
        messageId = self.rtest.get_all_testable_class()
        print(f"获取所有可测试的类 , messageId = {messageId}")

    def rtest_get_constructor(self, args=None):
        """获取指定类的所有初始化方法 参数：classId"""
        if not self.rtest:
            print("测试框架未连接，请调用 connect")
            return

        if not args or len(args) < 1:
            print("用法: init classId")
            return

        messageId = self.rtest.get_testable_constructor_by_class(args[0])
        print(f"获取指定类的所有初始化方法 , messageId = {messageId}")

    def rtest_get_method(self, args=None):
        """获取指定类所有的可测试方法 参数：classId"""
        if not self.rtest:
            print("测试框架未连接，请调用 connect")
            return

        if not args or len(args) < 1:
            print("用法: method classId")
            return

        messageId = self.rtest.get_testable_methods_by_class(args[0])
        print(f"获取指定类所有的可测试方法 , messageId = {messageId}")

    def rtest_execute_init(self, args=None):
        """执行指定类的初始化方法 参数：constructorId，data[]"""
        if not self.rtest:
            print("测试框架未连接，请调用 connect")
            return

        if not args or len(args) < 1:
            print("用法: create constructorId param1 param2 ...")
            return

        messageId = self.rtest.execute_init(args[0], args[1:])
        print(f"执行指定类的初始化方法 , messageId = {messageId}")

    def rtest_execute_method(self, args=None):
        """执行指定可测试方法 参数：methodId，data[]"""
        if not self.rtest:
            print("测试框架未连接，请调用 connect")
            return

        if not args or len(args) < 1:
            print("用法: execute methodId param1 param2 ...")
            return

        messageId = self.rtest.execute_method(args[0], args[1:])
        print(f"执行指定可测试方法 , messageId = {messageId}")

    def rtest_execute_return(self, args=None):
        """提供指定可回调函数返回值 参数：callbackId，data"""
        if not self.rtest:
            print("测试框架未连接，请调用 connect")
            return

        if not args or not len(args) == 2:
            print("用法: return callbackId returnValue")
            return

        messageId = self.rtest.execute_callback_return(args[0], args[1])
        print(f"提供指定可回调函数返回值 , messageId = {messageId}")

    def rtest_execute_into(self, args=None):
        """直接使某个类的进入可执行方法状态 参数：sdkname"""
        if not self.rtest:
            print("测试框架未连接，请调用 connect")
            return

        if not args or not len(args) == 1:
            print("用法: into XXXSDK")
            return

        messageId_g = None

        class AnonymousCallback(RTest.RTestCallBack):

            def __init__(self1):
                self1.class_id = None

            def on_get_all_class_success(self1, messageId: str, classList: list):
                # print(f"匿名回调: 收到所有类成功, messageId: {messageId}, 类数量: {len(classList)}")
                success = False
                for item in classList:
                    if args[0] in item.sdkName:
                        self1.class_id = item.id
                        messageId_g = self.rtest.get_testable_constructor_by_class(self1.class_id)
                        success = True
                        break
                if not success:
                    self.rtest_callback.remove_callback(anonymous_callback)

            def on_get_class_constructor_success(self1, messageId: str, constructorList: list):
                # print(f"匿名回调: 收到构造器成功, messageId: {messageId}")
                success = False
                for item in constructorList:
                    if len(item.paramWrappers) == 0:
                        messageId_g = self.rtest.execute_init(item.id)
                        success = True
                        break
                if not success:
                    self.rtest_callback.remove_callback(anonymous_callback)

            def on_execute_init_success(self1, messageId: str, objectId: str):
                # print(f"匿名回调: 初始化成功, messageId: {messageId}, 对象ID: {objectId}")
                messageId_g = self.rtest.get_testable_methods_by_class(self1.class_id)

            def on_get_class_method_success(self1, messageId: str, methodList: list):
                # print(f"匿名回调: 收到方法成功, messageId: {messageId}")
                self.rtest_callback.remove_callback(anonymous_callback)

            def on_execute_method_success(self1, messageId: str, returnData: Any):
                print()
                # print(f"匿名回调: 方法执行成功, messageId: {messageId}, 返回数据: {returnData}")

            def on_callback_success(self1, messageId: str, callbackId: str, callbackName: str, callbackArgs: list):
                print()
                # print(f"匿名回调: 回调成功, messageId: {messageId}, 回调ID: {callbackId}")

            def on_callback_return_success(self1, messageId: str, callbackId: str):
                print()
                # print(f"匿名回调: 回调返回成功, messageId: {messageId}, 回调ID: {callbackId}")

            def on_message_error(self1, messageId, responseCode, responseMsg):
                # print(f"匿名回调: 错误, messageId: {messageId}, 代码: {responseCode}, 消息: {responseMsg}")
                self.rtest_callback.remove_callback(anonymous_callback)

        # 创建实例并添加到管理器
        anonymous_callback = AnonymousCallback()
        self.rtest_callback.add_callback(anonymous_callback)
        messageId_g = self.rtest.get_all_testable_class()


def main():
    """主函数"""
    processor = CommandProcessor()

    command_history = []
    # history_index = 0

    if sys.platform in ['darwin', 'linux', 'linux2']:
        import readline
        readline.set_auto_history(True)

    print("欢迎使用RTest命令行工具！")
    print("输入 'help' 查看可用命令，输入 'exit' 退出程序")

    while True:
        try:
            user_input = input("> ").strip()

            if not user_input.strip():
                continue

            if not command_history or user_input != command_history[-1]:
                command_history.append(user_input)
                # history_index = len(command_history)

            processor.process_command(user_input)

        except KeyboardInterrupt:
            print("\n程序中断，正在退出...")
            processor.exit_app()
        except EOFError:
            print("\n输入结束，正在退出...")
            processor.exit_app()
        except Exception as e:
            print(f"\n发生错误: {e}")
            processor.exit_app()


if __name__ == "__main__":
    main()
