# Test

Test is an Android SDK interface testing framework: a PC (or a client written in any language) connects to
an Android device over a Socket and remotely executes SDK classes and methods marked with annotations,
inspects return values and receives interface callbacks — no extra testing code required.

- `test` — annotation library (`JMCore-test`): `@TestAbleClass` / `@TestAble`
- `testprotocol` — communication protocol (`JMCore-test-protocol`): message models, response models, frame codec, zero dependencies
- `testcore` — framework core (`JMCore-test-core`): class scanning, reflective invocation, interface callback proxying, socket server
- `testapp` — reference App (UI shell): hosts testcore with server/client connection modes; replace with your own UI
- `python` — Python reference client: command-line tool and example demonstrating the protocol

## Dependencies (JitPack)

```groovy
// Annotation library (marks testable classes and methods)
implementation 'com.github.wjjm555:JMCore-test:1.0.0'
// Communication protocol (for custom clients or custom UI)
implementation 'com.github.wjjm555:JMCore-test-protocol:1.0.0'
// Framework core (start the test service in your app)
implementation 'com.github.wjjm555:JMCore-test-core:1.0.0'
```

`JMCore-test-core` depends on [JMCore-process](https://github.com/wjjm555/JMCore-process) (process framework), resolved transitively via JitPack.

## Quick Start

### 1. Mark testable SDK classes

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

### 2. Integrate testcore in your app

`TestManager` is the entry point; host it in a Service so the UI can bind to it:

```java
TestManager testManager = new TestManager(context); // scans all @TestAbleClass in the APK on creation

testManager.registerTestConnectListener(listener);   // connection state callback
testManager.startSocketServer(6789);                 // act as server, wait for clients
// or
testManager.startSocketClient("192.168.1.2", 6789);  // act as client, connect to a server
```

Classes without `@TestAbleClass` can also be registered into the test environment at runtime:

```java
// Un-annotated class: all public constructors are initialization methods, all declared methods are testable
testManager.addTestableClass("DemoSDK", MyClass.class);
testManager.addTestableClass("DemoSDK", "comment", MyClass.class); // with a comment

// Annotated class: the annotation's sdk/comment/initialization definitions are used (annotation wins)
testManager.addTestableClass(AnnotatedClass.class);
```

Alternatively install the `testapp` APK (attached to GitHub Releases); the app can switch between server/client modes.

### 3. Connect and execute from a client

Python client (`python/` directory):

```bash
# Interactive command line (app as server, this machine as client)
python TestCommand.py
> connect 6789
> class              # get all testable classes
> init <classId>     # get initialization methods of the class
> create <constructorId> 10010 "HAHA"   # execute an initialization method
> method <classId>   # get testable methods of the class
> execute <methodId> ""                # execute a method
```

Or drive the full flow with callbacks as in `TestExample.py`. Clients can be implemented in any language by following the protocol below.

## Annotations

### @TestAbleClass

Marks a testable class. `sdk` is required (SDK name, used by clients to filter classes).

`@TestAbleClass` is optional: classes registered at runtime with `addTestableClass(...)` are testable as well.
For un-annotated classes all public constructors become initialization methods and all declared methods
are testable; for annotated classes the annotation definition wins.

| Attribute | Type | Default | Description |
| --- | --- | --- | --- |
| sdk | String | required | SDK name |
| comment | String | "" | Class comment |
| allMethodTestAble | boolean | false | When true, all methods not marked with @TestAble are testable |

### @TestAble

Marks testable methods, constructors, method parameters and fields.

| Attribute | Type | Default | Description |
| --- | --- | --- | --- |
| comment | String | "" | Comment |
| initialization | boolean | false | When true, the method/constructor is an initialization method (used to create instances) |
| unableDeliver | boolean | false | When true, the return value/parameter cannot be delivered (e.g. Context, custom objects); the framework references it by object ID |
| mainThread | boolean | false | When true, the method runs on the main thread |

## Communication Protocol

Clients in any language can talk to the Android Test framework by implementing this protocol.

### Wire format

Each frame = **4-byte big-endian length prefix + UTF-8 encoded JSON content**. Frame payloads over 16 MB are rejected by the server.

### Message structure

```json
MessageWrapper = { "id": 1234567890, "type": 1, "data": "..." }
```

- `id`: message ID (client-defined, usually a millisecond timestamp); the response carries the same `id`
- `type`: message type (see table below)
- `data`: JSON string. Requests carry a `MessageChildWrapper`, responses carry a `TestResponse`

```json
MessageChildWrapper = { "id": "classId/methodId/callbackId", "name": "method name", "data": "params JSON array" }
TestResponse       = { "code": 0, "msg": "Success", "data": ... }
```

### Message types (type)

| Value | Name | Direction | Description |
| --- | --- | --- | --- |
| 1 | GET_ALL_CLASS | request | Get all testable classes; response data is `ClassWrapper[]` |
| 2 | GET_CLASS_METHOD | request | Get testable methods of a class; response data is `MethodWrapper[]` |
| 3 | GET_CLASS_CONSTRUCTOR | request | Get initialization methods of a class; response data is `ConstructorWrapper[]` |
| 11 | EXECUTE_INIT | request | Execute an initialization method; data.id = constructor ID, data.data = params JSON array |
| 12 | EXECUTE_METHOD | request | Execute a testable method; data.id = method ID, data.data = params JSON array |
| 21 | CALLBACK | Android → client | Interface callback; data.id = callback ID, data.name = callback method name, data.data = callback args JSON array |
| 22 | CALLBACK_RETURN | request | Return the value of a callback method; data.id = callback ID, data.data = return value JSON |

### Response codes (TestResponse.code)

| Value | Name | Description |
| --- | --- | --- |
| 0 | Success | Success |
| -1 | Error | Execution error; msg carries the error message |
| -1000 | NotExist | The requested content does not exist |
| -1001 | Existed | The object to create already exists |
| -1002 | ParamError | Parameter error |
| -10000 | Unknown | Unknown error |

### Interface parameters and callbacks

When a method parameter is an interface (e.g. `void test8(DemoInterface listener)`), the client may pass
`{"methodName": "returnValueJson", ...}` with `EXECUTE_INIT` / `EXECUTE_METHOD` to provide immediate return
values for the interface methods. When a method without a pre-supplied return value is invoked, the Android
side sends a `CALLBACK` message and the client must reply with `CALLBACK_RETURN` (the Android side blocks while waiting).

The `java.util` interfaces `List` / `Map` / `Set` / `Collection` are data interfaces: they are deserialized
by Gson as ordinary objects and do not take part in the callback mechanism above.

### Typical flow

```
GET_ALL_CLASS → ClassWrapper[] (take classId)
GET_CLASS_CONSTRUCTOR(classId) → ConstructorWrapper[] (take constructorId)
EXECUTE_INIT(constructorId, [params...]) → class ID
GET_CLASS_METHOD(classId) → MethodWrapper[] (take methodId)
EXECUTE_METHOD(methodId, [params...]) → return value
```

## Python Client

The `python/` directory contains the reference implementation:

- `Test.py` — protocol and connection wrapper (client and server modes)
- `TestCommand.py` — interactive command-line tool
- `TestExample.py` — callback-driven full-flow example

## Build

```bash
./gradlew test              # all unit tests
./gradlew assembleRelease   # release artifacts of every module (including the testapp APK)
```

## Releases

- Library modules are published as AARs via JitPack: `JMCore-test`, `JMCore-test-protocol`, `JMCore-test-core`
- The `testapp` APK is attached to GitHub Releases

## License

Apache License 2.0
