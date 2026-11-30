package com.wjjm.vehicle.testapp.test;

import android.util.Log;

import com.wjjm.vehicle.test.annotation.TestAble;
import com.wjjm.vehicle.test.annotation.TestAbleClass;

@TestAbleClass(sdk = "DemoAllMethodTest", comment = "This is allMethodTestAble Demo SDK", allMethodTestAble = true)
public class DemoAllMethodTest {
    static String TAG = DemoAllMethodTest.class.getSimpleName();

    @TestAble(initialization = true)
    public DemoAllMethodTest() {
        Log.i(TAG, "DemoAllMethodTest");
    }

    public int add(int a, int b) {
        Log.i(TAG, "add:" + a + "-" + b);
        return a + b;
    }

    public String echo(String s) {
        Log.i(TAG, "echo:" + s);
        return s;
    }
}
