package com.wjjm.vehicle.testcore;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.Context;

import com.wjjm.vehicle.testcore.process.TestCallBack;
import com.wjjm.vehicle.testprotocol.TestResponse;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

public abstract class Test {

    protected boolean securityAble = false;

    public final void setSecurityAble(boolean securityAble) {
        this.securityAble = securityAble;
    }

    public abstract void loadDexFile(String packageCodePath);

    /**
     * 运行时动态注册可测试类，无需 @TestAbleClass 注解。
     * 已注解类沿用注解中的 sdk/comment/初始化方法定义；未注解类以传入的 sdk 为准，
     * 全部 public 构造方法均可作为初始化方法，全部声明方法均可测试。
     */
    public abstract void addTestableClass(Class<?> clazz);

    public abstract void addTestableClass(String sdk, Class<?> clazz);

    public abstract void addTestableClass(String sdk, String comment, Class<?> clazz);

    public abstract TestResponse getAllTestableClassNames();

    public abstract TestResponse getTestableClassAllMethods(String classId);

    public abstract TestResponse getTestableClassAllConstructors(String classId);

    public abstract TestResponse getTestableClassAllFields(String classId);

    public abstract TestResponse initClass(long requestId, String methodId, String paramsJson);

    public abstract TestResponse invokeClassMethod(long requestId, String methodId, String paramsJson);

    public abstract TestResponse invokeCallReturn(String methodId, String paramsJson);

    private final Set<TestCallBack> testCallBacks = new CopyOnWriteArraySet<>();

    public final void addTestCallBack(TestCallBack socketOutPutInterface) {
        testCallBacks.add(socketOutPutInterface);
    }

    public final void removeTestCallBack(TestCallBack socketOutPutInterface) {
        testCallBacks.remove(socketOutPutInterface);
    }

    public Set<TestCallBack> getTestCallBacks() {
        return testCallBacks;
    }

    protected final Context getContext() {
        return Objects.requireNonNull(getCApplication()).getBaseContext();
    }

    @SuppressLint("PrivateApi")
    protected final Application getMApplication() {
        try {
            Class<?> activityThreadClass = Class.forName("android.app.ActivityThread");
            Object activityThread;
            activityThread = activityThreadClass.getMethod("currentActivityThread").invoke(null);
            @SuppressLint("DiscouragedPrivateApi") Field activitiesField = activityThreadClass.getDeclaredField("mInitialApplication");
            activitiesField.setAccessible(true);
            return (Application) activitiesField.get(activityThread);
        } catch (IllegalAccessException | NoSuchFieldException | ClassNotFoundException |
                 InvocationTargetException | NoSuchMethodException e) {
            e.printStackTrace();
        }
        return null;
    }


    @SuppressLint("PrivateApi")
    protected final Application getCApplication() {
        try {
            return (Application) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null, (Object[]) null);
        } catch (ClassNotFoundException | InvocationTargetException | IllegalAccessException |
                 NoSuchMethodException e) {
            e.printStackTrace();
        }
        return null;
    }


    @SuppressLint("PrivateApi")
    protected final Application getGApplication() {
        try {
            return (Application) Class.forName("android.app.AppGlobals").getMethod("getInitialApplication").invoke(null, (Object[]) null);
        } catch (ClassNotFoundException | InvocationTargetException | IllegalAccessException |
                 NoSuchMethodException e) {
            e.printStackTrace();
        }
        return null;
    }

}
