package com.wjjm.vehicle.testcore;

import com.wjjm.vehicle.testcore.process.TestCallBack;
import com.wjjm.vehicle.testprotocol.TestResponse;

public interface TestInterface {

    void registerTestConnectListener(TestConnectListener listener);

    void unregisterTestConnectListener(TestConnectListener listener);

    /**
     * 运行时动态注册可测试类，无需 @TestAbleClass 注解。
     * 已注解类沿用注解定义；未注解类的 public 构造方法均可初始化、全部方法可测试。
     */
    void addTestableClass(Class<?> clazz);

    void addTestableClass(String sdk, Class<?> clazz);

    void addTestableClass(String sdk, String comment, Class<?> clazz);

    void startSocketServer(int port);

    void stopSocketServer();

    void startSocketClient(String ip, int port);

    void stopSocketClient();
}
