package com.wjjm.vehicle.testapp;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;

import com.wjjm.vehicle.testcore.TestConnectListener;
import com.wjjm.vehicle.testcore.TestInterface;
import com.wjjm.vehicle.testcore.TestManager;
import com.wjjm.vehicle.testapp.test.DemoDynamicSDK;


public class MyService extends Service {

    private TestManager testManager;

    public MyService() {
    }

    @Override
    public void onCreate() {
        super.onCreate();
        testManager = new TestManager(getBaseContext());
        // 运行时动态注册未注解的可测试类
        testManager.addTestableClass("DemoDynamicSDK", DemoDynamicSDK.class);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return new MyBinder();
    }

    class MyBinder extends Binder implements TestInterface {
        @Override
        public void registerTestConnectListener(TestConnectListener listener) {
            testManager.registerTestConnectListener(listener);
        }

        @Override
        public void unregisterTestConnectListener(TestConnectListener listener) {
            testManager.unregisterTestConnectListener(listener);
        }

        @Override
        public void addTestableClass(Class<?> clazz) {
            testManager.addTestableClass(clazz);
        }

        @Override
        public void addTestableClass(String sdk, Class<?> clazz) {
            testManager.addTestableClass(sdk, clazz);
        }

        @Override
        public void addTestableClass(String sdk, String comment, Class<?> clazz) {
            testManager.addTestableClass(sdk, comment, clazz);
        }

        public void startSocketServer(int port) {
            testManager.startSocketServer(port);
        }

        public void stopSocketServer() {
            testManager.stopSocketServer();
        }

        @Override
        public void startSocketClient(String ip, int port) {
            testManager.startSocketClient(ip, port);
        }

        @Override
        public void stopSocketClient() {
            testManager.stopSocketClient();
        }

    }
}