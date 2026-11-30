package com.wjjm.vehicle.testapp;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;

import com.wjjm.vehicle.testcore.TestConnectListener;
import com.wjjm.vehicle.testcore.TestInterface;
import com.wjjm.vehicle.testcore.TestManager;


public class MyService extends Service {

    private TestManager testManager;

    public MyService() {
    }

    @Override
    public void onCreate() {
        super.onCreate();
        testManager = new TestManager(getBaseContext());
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