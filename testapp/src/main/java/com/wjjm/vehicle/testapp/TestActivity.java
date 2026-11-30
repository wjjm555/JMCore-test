package com.wjjm.vehicle.testapp;


import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.wjjm.vehicle.process.Actuator;
import com.wjjm.vehicle.process.PContext;
import com.wjjm.vehicle.testapp.process.TestProcess;
import com.wjjm.vehicle.testcore.Test;
import com.wjjm.vehicle.testcore.TestImp;
import com.wjjm.vehicle.testprotocol.TestResponse;
import com.wjjm.vehicle.testprotocol.model.ClassWrapper;
import com.wjjm.vehicle.testprotocol.model.ConstructorWrapper;
import com.wjjm.vehicle.testprotocol.model.MethodWrapper;

import net.bytebuddy.ByteBuddy;
import net.bytebuddy.android.AndroidClassLoadingStrategy;
import net.bytebuddy.implementation.FixedValue;
import net.bytebuddy.matcher.ElementMatchers;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

public class TestActivity extends AppCompatActivity {

    String TAG = getClass().getSimpleName();

    Test rTest = new TestImp();

    Gson gson = new Gson();

    Actuator actuator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test);

        actuator = new Actuator.Builder().create();

        rTest.loadDexFile(getPackageCodePath());

//        rTest.addTestCallBack((requestId, callbackId, args) -> {
//            Log.w(TAG, "onBack requestId:" + requestId + " callbackId" + callbackId);
//            Log.w(TAG, "onBack args:" + Arrays.toString(args));


//            new Thread(() -> {
//                try {
//                    Thread.sleep(2000);
//                } catch (InterruptedException e) {
//                    throw new RuntimeException(e);
//                }
//                TestResponse response = rTest.invokeCallReturn(callbackId, "HAHAHAHA");
//                Log.w(TAG, "invokeCallReturn:" + response.getMsg());
//            }).start();


//        });

        onButton1Click(null);
    }

    String[] constructorIds = null, methodIds = null;

    public void onButton1Click(View view) {
        TestResponse response = rTest.getAllTestableClassNames();
        Log.w(TAG, "getAllTestableClassNames:" + response);

        List<ClassWrapper> classWrappers = (List<ClassWrapper>) response.getData();
        String classID = classWrappers.get(0).getId();

        TestResponse response2 = rTest.getTestableClassAllConstructors(classID);
        Log.w(TAG, "getTestableClassAllConstructors:" + response2.getMsg());

        List<ConstructorWrapper> constructorWrappers = (List<ConstructorWrapper>) response2.getData();
        constructorIds = new String[constructorWrappers.size()];

        for (int i = 0; i < constructorWrappers.size(); ++i) {
            ConstructorWrapper constructorWrapper = constructorWrappers.get(i);
            Log.w(TAG, "ConstructorWrapper:" + constructorWrapper);
            constructorIds[i] = constructorWrapper.getId();
        }

        TestResponse response3 = rTest.getTestableClassAllMethods(classID);
        Log.w(TAG, "getTestableClassAllMethods:" + response3.getMsg());

        List<MethodWrapper> methodWrapperList = (List<MethodWrapper>) response3.getData();
        methodIds = new String[methodWrapperList.size()];

        for (int i = 0; i < methodWrapperList.size(); ++i) {
            MethodWrapper methodWrapper = methodWrapperList.get(i);
            Log.w(TAG, "MethodWrapper:" + methodWrapper);
            methodIds[i] = methodWrapper.getId();
        }

        TestResponse response4 = rTest.initClass(System.currentTimeMillis(), constructorIds[2], "[\"10010\",\"HAHA\"]");
        Log.w(TAG, "initClass:" + response4);
    }

    public void onButton2Click(View view) {
        TestResponse response1 = rTest.invokeClassMethod(System.currentTimeMillis(), methodIds[0], "");
        Log.w(TAG, "invokeClassMethod:" + response1);

        TestResponse response2 = rTest.invokeClassMethod(System.currentTimeMillis(), methodIds[7], "");
        Log.w(TAG, "invokeClassMethod:" + response2);

        TestResponse response3 = rTest.invokeClassMethod(System.currentTimeMillis(), methodIds[8], "");
        Log.w(TAG, "invokeClassMethod:" + response3);

        TestResponse response4 = rTest.invokeClassMethod(System.currentTimeMillis(), methodIds[9], "[1]");
        Log.w(TAG, "invokeClassMethod:" + response4);

        TestResponse response5 = rTest.invokeClassMethod(System.currentTimeMillis(), methodIds[10], "[\"100\"]");
        Log.w(TAG, "invokeClassMethod:" + response5);

        TestResponse response6 = rTest.invokeClassMethod(System.currentTimeMillis(), methodIds[11], "[\"{\\\"data\\\":[111.0,222.0],\\\"id\\\":666,\\\"list\\\":[\\\"One\\\",\\\"Two\\\"],\\\"name\\\":\\\"CJM\\\"}\"]");
        Log.w(TAG, "invokeClassMethod:" + response6);

        TestResponse response7 = rTest.invokeClassMethod(System.currentTimeMillis(), methodIds[12], "[\"{\\\"onTest5\\\":\\\"CJM\\\",\\\"onTest4\\\":999}\"]");
        Log.w(TAG, "invokeClassMethod:" + response7);

        TestResponse response8 = rTest.invokeClassMethod(System.currentTimeMillis(), methodIds[13], "[\"{\\\"onTest5\\\":\\\"CJM\\\",\\\"onTest4\\\":999}\"]");
        Log.w(TAG, "invokeClassMethod:" + response8);

        TestResponse response9 = rTest.invokeClassMethod(System.currentTimeMillis(), methodIds[1], "[\"WAHAHAHA\",\"{\\\"onTest5\\\":\\\"CJM\\\",\\\"onTest4\\\":999}\"]");
        Log.w(TAG, "invokeClassMethod:" + response9);

        TestResponse response10 = rTest.invokeClassMethod(System.currentTimeMillis(), methodIds[2], "[\"{\\\"onTest5\\\":\\\"CJM\\\",\\\"onTest4\\\":999}\",\"{\\\"id\\\":189}\"]");
        Log.w(TAG, "invokeClassMethod:" + response10);

        TestResponse response11 = rTest.invokeClassMethod(System.currentTimeMillis(), methodIds[3], "");
        Log.w(TAG, "invokeClassMethod:" + response11);

        TestResponse response12 = rTest.invokeClassMethod(System.currentTimeMillis(), methodIds[4], "");
        Log.w(TAG, "invokeClassMethod:" + response12);
    }

    public void onButton3Click(View view) {

        TestResponse response13 = rTest.invokeClassMethod(System.currentTimeMillis(), methodIds[5], "");
        Log.w(TAG, "invokeClassMethod:" + response13);

        String data = response13.getData().toString();

        TestResponse response14 = rTest.invokeClassMethod(System.currentTimeMillis(), methodIds[6], "[\"" + data + "\"]");
        Log.w(TAG, "invokeClassMethod:" + response14);

    }

    public void onButton4Click(View view) {
//        actuator.executeOnMain();

//        new Thread(this::testLock).start();
//        try {
//            AndroidClassLoadingStrategy loadingStrategy = new AndroidClassLoadingStrategy.Wrapping(getCacheDir());
//
//            String helloWorld = new ByteBuddy().with(TypeValidation.DISABLED)
//                    .subclass(Object.class)
//                    .method(ElementMatchers.named("toString"))
//                    .intercept(FixedValue.value("Hello World!"))
//                    .make()
//                    .load(getClass().getClassLoader(), loadingStrategy)
//                    .getLoaded()
//                    .newInstance()
//                    .toString();
//
//            Log.w(TAG, "onButton4Click:" + helloWorld);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
    }

    public void onButton5Click(View view) {
        Log.w(TAG, "onButton5Click thread: " + Thread.currentThread());
        try {
            AndroidClassLoadingStrategy loadingStrategy = new AndroidClassLoadingStrategy.Wrapping(getCacheDir());

            TestListener listener = (TestListener) new ByteBuddy()
                    .subclass(Object.class).implement(TestListener.class)
                    .method(ElementMatchers.named("onTest")).intercept(FixedValue.originType())
                    .method(ElementMatchers.named("onTest2")).intercept(FixedValue.value(111))
                    .make().load(getClassLoader(), loadingStrategy).getLoaded().newInstance();

            MyInvocationHandler handler = new MyInvocationHandler(listener);
            TestListener proxyInstance = (TestListener) Proxy.newProxyInstance(TestListener.class.getClassLoader(), new Class[]{TestListener.class}, handler);
            testInterface(proxyInstance);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void onButton6Click(View view) {
        new Thread() {
            @Override
            public void run() {
                Log.w(TAG, "executeOnMain:start");
                Future<String> future = actuator.submitOnMain(TestProcess.class, Optional.empty(), new TestPContext(), null, "");
                try {
                    String a = future.get();
                    Log.w(TAG, "executeOnMain:get:"+a);
                } catch (ExecutionException | InterruptedException e) {
                }
                Log.w(TAG, "executeOnMain:end");
            }
        }.start();
    }

    public void onButton7Click(View view) {
        Log.w(TAG, "onButton7Click: " + Thread.currentThread());
    }

    public void testInterface(TestListener listener) {
        Log.w(TAG, "testInterface thread: " + Thread.currentThread());
        int a = listener.onTest2();
        Log.w(TAG, "onTest2:" + a);
        listener.onTest();
    }


    public interface TestListener {
        void onTest();

        int onTest2();

        String onTest3(long time);
    }

    public class MyInvocationHandler implements InvocationHandler {
        private final Object target;

        public MyInvocationHandler(Object target) {
            this.target = target;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            Log.w(TAG, "Before thread: " + Thread.currentThread());
//            Log.w(TAG, "Before method: " + Void.TYPE.equals(method.getReturnType()));
            Object result = method.invoke(target, args);
            Log.w(TAG, "After method: " + result);
            return result;
        }
    }

    public void testLock() {
        Log.w(TAG, "testLock start:" + this);
        try {
            wait(1000);
            Log.w(TAG, "testLock start sleep");
//            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        Log.w(TAG, "testLock end");
    }

    class TestPContext extends PContext {

    }

//    class MyTestInterface implements TestInterface {
//
//        @Override
//        public void onTest1() {
//
//        }
//
//        @Override
//        public void onTest2(TestClass data) {
//
//        }
//
//        @Override
//        public String onTest3(TestClassChild data) {
//            return null;
//        }
//    }

    private String EncryptAndDecrypt(String value) {
        if (TextUtils.isEmpty(value)) return "";
        byte[] bt = value.getBytes();
        for (int i = 0; i < bt.length; i++) {
            bt[i] = (byte) (bt[i] ^ (int) '^');
        }
        return new String(bt, 0, bt.length);
    }
}