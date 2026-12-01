package com.wjjm.vehicle.testapp.test;

import android.util.Log;

// 未加任何注解，通过 TestManager.addTestableClass 在运行时动态注册
public class DemoDynamicSDK {
    static String TAG = DemoDynamicSDK.class.getSimpleName();

    public DemoDynamicSDK() {
        Log.i(TAG, "init");
    }

    public DemoDynamicSDK(int a, String data) {
        Log.i(TAG, "init:" + a + "-" + data);
    }

    public String dynamicTest1(String str) {
        Log.i(TAG, "dynamicTest1:" + str);
        return str + "-DYNAMIC";
    }

    public int dynamicTest2(int a, int b) {
        Log.i(TAG, "dynamicTest2:" + a + "-" + b);
        return a * b;
    }
}
