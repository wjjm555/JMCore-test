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

    public abstract TestResponse getAllTestableClassNames();

    public abstract TestResponse getTestableClassAllMethods(String classId);

    public abstract TestResponse getTestableClassAllConstructors(String classId);

    public abstract TestResponse getTestableClassAllFields(String classId);

    public abstract TestResponse initClass(long requestId, String methodId, String paramsJson);

    public abstract TestResponse invokeClassMethod(long requestId, String methodId, String paramsJson);

    public abstract TestResponse invokeCallReturn(String methodId, String paramsJson);

    private final Set<TestCallBack> rTestCallBacks = new CopyOnWriteArraySet<>();

    public final void addTestCallBack(TestCallBack socketOutPutInterface) {
        rTestCallBacks.add(socketOutPutInterface);
    }

    public final void removeTestCallBack(TestCallBack socketOutPutInterface) {
        rTestCallBacks.remove(socketOutPutInterface);
    }

    public Set<TestCallBack> getTestCallBacks() {
        return rTestCallBacks;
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
