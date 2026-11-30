package com.wjjm.vehicle.testapp.test;


import android.content.Context;
import android.util.Log;

import com.wjjm.vehicle.test.annotation.TestAble;
import com.wjjm.vehicle.test.annotation.TestAbleClass;


@TestAbleClass(sdk = "DemoTestSDK", comment = "This is Demo Test SDK")
public class DemoTestSDK {
    static String TAG = DemoTestSDK.class.getSimpleName();

    @TestAble(initialization = true)
    public static DemoTestSDK getInstance() {
        Log.i(TAG, "getInstance");
        return new DemoTestSDK();
    }

    @TestAble(initialization = true)
    public DemoTestSDK() {
        Log.i(TAG, "TestSDK");
    }

    @TestAble(initialization = true)
    public DemoTestSDK(int a, String data) {
        Log.i(TAG, "TestSDK:" + a + "-" + data);
    }

    @TestAble(initialization = true)
    public DemoTestSDK(DemoTestClassChild classChild) {
        Log.i(TAG, "TestSDK:" + classChild);
    }


    @TestAble(comment = "This is test1 method")
    void test1() {
        Log.i(TAG, "test1");
    }

    @TestAble
    int test2() {
        Log.i(TAG, "test2");
        return 10010;
    }

    @TestAble
    String test3() {
        Log.i(TAG, "test3");
        return "10086";
    }

    @TestAble
    Integer test4(int i) {
        Log.i(TAG, "test4:" + i);
        return i + 100;
    }

    @TestAble
    String test5(String str) {
        Log.i(TAG, "test5:" + str);
        return str + "-HAHAHA";
    }

    @TestAble
    DemoTestClass test6(DemoTestClassChild classChild) {
        Log.i(TAG, "test6:" + classChild);
        return new DemoTestClass();
    }

    @TestAble
    void test8(DemoTestInterface testInterface) {
        Log.i(TAG, "test8:" + testInterface);

        new Thread(() -> {
            try {
                Log.i(TAG, "Thread start");
                Thread.sleep(1000);
            } catch (InterruptedException e) {
            }

            Log.i(TAG, "onTest1 start");
            testInterface.onTest1();
            Log.i(TAG, "onTest1 end:");


            Log.i(TAG, "onTest2 start");
            testInterface.onTest2(100, "WuHaHa", new DemoTestClass());
            Log.i(TAG, "onTest2 end:");

            Log.i(TAG, "Thread end");
        }).start();


    }

    @TestAble
    int test9(DemoTestInterface testInterface) {
        Log.i(TAG, "test9:" + testInterface);

        new Thread(() -> {
            try {
                Log.i(TAG, "Thread start");
                Thread.sleep(1000);
            } catch (InterruptedException e) {
            }

//            Log.i(TAG, "onTest5 start");
//            String s = testInterface.onTest5();
//            Log.i(TAG, "onTest5 end:" + s);
//
//            Log.i(TAG, "onTest4 start");
//            int i = testInterface.onTest4();
//            Log.i(TAG, "onTest4 end:" + i);


            Log.i(TAG, "onTest3 start");
            String s = testInterface.onTest3(new DemoTestClassChild("This is onTest3", 10010));
            Log.i(TAG, "onTest3 end:" + s);

            Log.i(TAG, "Thread end");
        }).start();

        return 9;
    }

    @TestAble
    String test10(String str, DemoTestInterface testInterface) {
        Log.i(TAG, "test10:" + str + "--" + testInterface);

        new Thread(() -> {
            try {
                Log.i(TAG, "Thread start");
                Thread.sleep(1000);
            } catch (InterruptedException e) {
            }

//            Log.i(TAG, "onTest5 start");
//            String s = testInterface.onTest5();
//            Log.i(TAG, "onTest5 end:" + s);
//
            Log.i(TAG, "onTest4 start");
            int i = testInterface.onTest4(5);
            Log.i(TAG, "onTest4 end:" + i);


            Log.i(TAG, "Thread end");
        }).start();

        return "test10:" + str;
    }

    @TestAble
    int test11(DemoTestInterface testInterface, DemoTestClass testClass) {
        Log.i(TAG, "test11:" + testClass);
        return 11;
    }

    @TestAble(unableDeliver = true)
    Context test12() {
        Log.i(TAG, "test12");
        return null;
    }

    @TestAble
    Context test13() {
        Log.i(TAG, "test13");
        return null;
    }

    @TestAble(unableDeliver = true)
    DemoTestClass test14() {
        DemoTestClass testClass = new DemoTestClass();
        Log.i(TAG, "test14:" + testClass);
        return testClass;
    }

    @TestAble(mainThread = true)
    void test15(@TestAble(unableDeliver = true) DemoTestClass testClass) {
        Log.i(TAG, "test15:" + testClass);
    }

}
