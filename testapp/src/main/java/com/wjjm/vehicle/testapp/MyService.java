package com.wjjm.vehicle.testapp;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;

import com.wjjm.vehicle.testcore.TestConnectListener;
import com.wjjm.vehicle.testcore.TestInterface;
import com.wjjm.vehicle.testcore.TestManager;


public class MyService extends Service {

    private TestManager rTestManager;

    public MyService() {
    }

    @Override
    public void onCreate() {
        super.onCreate();
        rTestManager = new TestManager(getBaseContext());
    }

    @Override
    public IBinder onBind(Intent intent) {
        return new MyBinder();
    }

    class MyBinder extends Binder implements TestInterface {
        @Override
        public void registerTestConnectListener(TestConnectListener listener) {
            rTestManager.registerTestConnectListener(listener);
        }

        @Override
        public void unregisterTestConnectListener(TestConnectListener listener) {
            rTestManager.unregisterTestConnectListener(listener);
        }

        public void startSocketServer(int port) {
            rTestManager.startSocketServer(port);
        }

        public void stopSocketServer() {
            rTestManager.stopSocketServer();
        }

        @Override
        public void startSocketClient(String ip, int port) {
            rTestManager.startSocketClient(ip, port);
        }

        @Override
        public void stopSocketClient() {
            rTestManager.stopSocketClient();
        }

    }
}