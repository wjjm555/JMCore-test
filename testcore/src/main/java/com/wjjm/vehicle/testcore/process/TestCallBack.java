package com.wjjm.vehicle.testcore.process;

public interface TestCallBack {

    void onBack(long requestId, String callbackId, String callbackName, Object[] args);
}
