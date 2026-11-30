package com.wjjm.vehicle.testcore;

import com.wjjm.vehicle.testcore.process.TestCallBack;
import com.wjjm.vehicle.testprotocol.TestResponse;

public interface TestInterface {

    void registerTestConnectListener(TestConnectListener listener);

    void unregisterTestConnectListener(TestConnectListener listener);

    void startSocketServer(int port);

    void stopSocketServer();

    void startSocketClient(String ip, int port);

    void stopSocketClient();
}
