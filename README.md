# Test

Test 是一个 Android SDK 接口测试框架：PC 端（或任何语言的客户端）通过 Socket 连接 Android 设备，
远程执行设备内被注解标记的 SDK 类与方法，查看返回值、接收接口回调，无需为测试编写任何额外代码。

- `test` — 注解库（`JMCore-test`）：`@TestAbleClass` / `@TestAble`
- `testprotocol` — 通讯协议（`JMCore-test-protocol`）：消息模型、响应模型、帧编解码，零依赖
- `testcore` — 框架核心（`JMCore-test-core`）：类扫描、反射执行、接口回调代理、Socket 服务
- `testapp` — 参考 App（UI 壳）：引用 testcore 提供服务/客户端两种连接模式，可替换为自己的 UI
- `python` — Python 参考客户端：命令行工具与示例，演示协议用法，方便用任何语言实现客户端

## 依赖（JitPack）

```groovy
// 注解库（标记可测试的类与方法）
implementation 'com.github.wjjm555:JMCore-test:1.0.1'
// 通讯协议（自定义客户端或自定义 UI 时使用）
implementation 'com.github.wjjm555:JMCore-test-protocol:1.0.1'
// 框架核心（引用后即可在 App 中启动测试服务）
implementation 'com.github.wjjm555:JMCore-test-core:1.0.1'
```

`JMCore-test-core` 依赖 [JMCore-process](https://github.com/wjjm555/JMCore-process)（进程框架），由 JitPack 自动传递。

## 快速开始

### 1. 标记可测试的 SDK 类

```java
@TestAbleClass(sdk = "DemoSDK", comment = "This is Demo Test SDK")
public class DemoSDK {

    @TestAble(initialization = true)
    public static DemoSDK getInstance() { return new DemoSDK(); }

    @TestAble(initialization = true)
    public DemoSDK() { }

    @TestAble(initialization = true)
    public DemoSDK(int a, String data) { }

    @TestAble(comment = "This is test1 method")
    void test1() { }

    @TestAble
    int test2() { return 10010; }

    @TestAble
    String test3() { return "10086"; }

    @TestAble
    Integer test4(int i) { return i + 100; }

    @TestAble
    String test5(String str) { return str + "-HAHAHA"; }

    @TestAble
    DemoClass test6(DemoClassChild classChild) { return new DemoClass(); }

    @TestAble
    void test8(DemoInterface testInterface) { testInterface.onTest2(100, "WuHaHa", new DemoClass()); }

    @TestAble(mainThread = true)
    void test15(@TestAble(unableDeliver = true) DemoClass testClass) { }
}
```

### 2. 在 App 中集成 testcore

`TestManager` 是框架入口，可放在 Service 中供 UI 绑定：

```java
TestManager testManager = new TestManager(context); // 构造时自动扫描 APK 中所有 @TestAbleClass

testManager.registerTestConnectListener(listener);   // 连接状态回调
testManager.startSocketServer(6789);                 // 作为服务端等待客户端连接
// 或
testManager.startSocketClient("192.168.1.2", 6789);  // 作为客户端主动连接
```

没有 `@TestAbleClass` 注解的类也可以在运行时动态注册到测试环境：

```java
// 未注解类：全部 public 构造方法均可作为初始化方法，全部声明方法均可测试
testManager.addTestableClass("DemoSDK", MyClass.class);
testManager.addTestableClass("DemoSDK", "comment", MyClass.class); // 可附带注释

// 已注解类：沿用注解中的 sdk/comment/初始化方法定义（注解优先）
testManager.addTestableClass(AnnotatedClass.class);
```

也可以直接安装 `testapp` 的 APK（GitHub Release 提供），App 内即可切换服务端/客户端模式。

### 3. 客户端连接执行

Python 客户端（`python/` 目录）：

```bash
# 交互式命令行（App 作为服务端，本机作为客户端）
python TestCommand.py
> connect 6789
> class              # 获取所有可测试的类
> init <classId>     # 获取类的初始化方法
> create <constructorId> 10010 "HAHA"   # 执行初始化方法创建实例
> method <classId>   # 获取类的可测试方法
> execute <methodId> ""                # 执行方法
```

或参考 `TestExample.py` 以回调方式驱动完整流程。任何语言都可以按下方协议实现客户端。

## 注解说明

### @TestAbleClass

标注可测试的类。`sdk` 为必填项（SDK 名称，客户端按它筛选类）。

`@TestAbleClass` 不是必须的：通过 `addTestableClass(...)` 运行时注册的类同样可测试。
未注解类的全部 public 构造方法均作为初始化方法、全部声明方法可测试；
已注解类动态注册时以注解定义为准（注解优先）。

| 属性 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| sdk | String | 必填 | SDK 名称 |
| comment | String | "" | 类注释 |
| allMethodTestAble | boolean | false | 为 true 时所有未被 @TestAble 标注的方法均可测试 |

### @TestAble

标注可测试的方法、构造方法、方法参数、字段。

| 属性 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| comment | String | "" | 注释 |
| initialization | boolean | false | 为 true 时该方法/构造方法是初始化方法（创建实例用） |
| unableDeliver | boolean | false | 为 true 时返回值/参数不可传递（如 Context、自定义对象），框架用对象 ID 引用 |
| mainThread | boolean | false | 为 true 时该方法在主线程执行 |

## 通讯协议

任何语言的客户端实现以下协议即可与 Android 端 Test 框架通讯。

### 线格式

每帧 = **4 字节大端长度前缀 + UTF-8 编码的 JSON 内容**。单帧内容不超过 16 MB，超出将被服务端拒绝。

### 消息结构

```json
MessageWrapper = { "id": 1234567890, "type": 1, "data": "..." }
```

- `id`：消息 ID（客户端自定义，通常为毫秒时间戳），响应的 `id` 与请求一致
- `type`：消息类型（见下表）
- `data`：JSON 字符串。请求为 `MessageChildWrapper`，响应为 `TestResponse`

```json
MessageChildWrapper = { "id": "classId/methodId/callbackId", "name": "方法名", "data": "参数JSON数组" }
TestResponse       = { "code": 0, "msg": "Success", "data": ... }
```

### 消息类型（type）

| 值 | 名称 | 方向 | 说明 |
| --- | --- | --- | --- |
| 1 | GET_ALL_CLASS | 请求 | 获取所有可测试的类，响应 data 为 `ClassWrapper[]` |
| 2 | GET_CLASS_METHOD | 请求 | 获取指定类的可测试方法，响应 data 为 `MethodWrapper[]` |
| 3 | GET_CLASS_CONSTRUCTOR | 请求 | 获取指定类的初始化方法，响应 data 为 `ConstructorWrapper[]` |
| 11 | EXECUTE_INIT | 请求 | 执行初始化方法创建实例，data.id 为构造方法 ID，data.data 为参数 JSON 数组 |
| 12 | EXECUTE_METHOD | 请求 | 执行可测试方法，data.id 为方法 ID，data.data 为参数 JSON 数组 |
| 21 | CALLBACK | Android → 客户端 | 接口回调，data.id 为回调 ID，data.name 为回调方法名，data.data 为回调参数 JSON 数组 |
| 22 | CALLBACK_RETURN | 请求 | 回传回调方法的返回值，data.id 为回调 ID，data.data 为返回值 JSON |

### 响应码（TestResponse.code）

| 值 | 名称 | 说明 |
| --- | --- | --- |
| 0 | Success | 成功 |
| -1 | Error | 执行错误，msg 为错误信息 |
| -1000 | NotExist | 要获取的内容不存在 |
| -1001 | Existed | 要创建的对象已存在 |
| -1002 | ParamError | 参数错误 |
| -10000 | Unknown | 未知错误 |

### 接口参数与回调

方法参数是接口类型时（如 `void test8(DemoInterface listener)`），客户端在调用 `EXECUTE_INIT` / `EXECUTE_METHOD`
时传入 `{"方法名": "返回值JSON", ...}` 指定接口方法的即时返回值；未指定的方法被调用时，Android 端会
发送 `CALLBACK` 消息，客户端须以 `CALLBACK_RETURN` 回传返回值（Android 端会阻塞等待）。

`java.util` 的 `List` / `Map` / `Set` / `Collection` 属于数据接口，按普通对象由 Gson 反序列化，
不参与上述回调机制。

### 典型流程

```
GET_ALL_CLASS → ClassWrapper[]（取 classId）
GET_CLASS_CONSTRUCTOR(classId) → ConstructorWrapper[]（取 constructorId）
EXECUTE_INIT(constructorId, [参数...]) → 类 ID
GET_CLASS_METHOD(classId) → MethodWrapper[]（取 methodId）
EXECUTE_METHOD(methodId, [参数...]) → 返回值
```

## Python 客户端

`python/` 目录为参考实现：

- `Test.py` — 协议与连接封装（客户端/服务端两种模式）
- `TestCommand.py` — 交互式命令行工具
- `TestExample.py` — 回调驱动的完整流程示例

## 构建

```bash
./gradlew test              # 全部单元测试
./gradlew assembleRelease   # 各模块 release 产物（含 testapp APK）
```

## 发布

- 库模块通过 JitPack 发布 AAR：`JMCore-test`、`JMCore-test-protocol`、`JMCore-test-core`
- `testapp` 的 APK 随 GitHub Release 发布

## License

Apache License 2.0
