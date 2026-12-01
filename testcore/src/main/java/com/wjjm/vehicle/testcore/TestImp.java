package com.wjjm.vehicle.testcore;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import com.wjjm.vehicle.process.MainThreadExecutorService;
import com.wjjm.vehicle.test.annotation.TestAble;
import com.wjjm.vehicle.test.annotation.TestAbleClass;
import com.wjjm.vehicle.testcore.process.TestCallBack;
import com.wjjm.vehicle.testprotocol.TestResponse;
import com.wjjm.vehicle.testprotocol.model.ClassWrapper;
import com.wjjm.vehicle.testprotocol.model.ConstructorWrapper;
import com.wjjm.vehicle.testprotocol.model.MethodWrapper;
import com.wjjm.vehicle.testprotocol.model.ParamWrapper;

import net.bytebuddy.ByteBuddy;
import net.bytebuddy.android.AndroidClassLoadingStrategy;
import net.bytebuddy.dynamic.DynamicType;
import net.bytebuddy.implementation.FixedValue;
import net.bytebuddy.implementation.Implementation;
import net.bytebuddy.implementation.StubMethod;
import net.bytebuddy.matcher.ElementMatchers;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Parameter;
import java.lang.reflect.Proxy;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.LockSupport;

import dalvik.system.DexFile;

public class TestImp extends Test {

    private String TAG = getClass().getSimpleName();

    private final Map<String, Class<?>> classMap = new ConcurrentHashMap<>();

    // 运行时动态注册的类（无 @TestAbleClass 注解）的元数据；注解存在时以注解为准
    private final Map<Class<?>, DynamicClassInfo> dynamicClassMap = new ConcurrentHashMap<>();

    private final Map<String, Method> methodMap = new ConcurrentHashMap<>();

    private final Map<String, Constructor<?>> constructorMap = new ConcurrentHashMap<>();

    private final Map<String, String> methodClassAssociationMap = new ConcurrentHashMap<>();

    private final Map<String, Object> classObjectMap = new ConcurrentHashMap<>();

    private final Map<String, Object> unableDeliverObjectMap = new ConcurrentHashMap<>();

    private final Map<String, String> returnValueMap = new ConcurrentHashMap<>();

    private final Map<String, Thread> returnThreadMap = new ConcurrentHashMap<>();

    private final Map<String, String> securityMap = new ConcurrentHashMap<>();

    private final Gson gson = new Gson();

    private AndroidClassLoadingStrategy loadingStrategy;

    private final MainThreadExecutorService mainThreadExecutorService = new MainThreadExecutorService();

    private final MessageDigest md;

    public TestImp() {
        try {
            md = MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * 反射检查APK下所有Class
     */
    @Override
    public void loadDexFile(String packageCodePath) {
        DexFile df;
        try {
            df = new DexFile(packageCodePath);
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
        for (Enumeration<String> iter = df.entries(); iter.hasMoreElements(); ) {
            String className = iter.nextElement();
            analysisClass(className);
        }
    }

    private static class DynamicClassInfo {
        final String sdk;
        final String comment;

        DynamicClassInfo(String sdk, String comment) {
            this.sdk = sdk;
            this.comment = comment;
        }
    }

    @Override
    public void addTestableClass(Class<?> clazz) {
        addTestableClass(null, null, clazz);
    }

    @Override
    public void addTestableClass(String sdk, Class<?> clazz) {
        addTestableClass(sdk, null, clazz);
    }

    @Override
    public void addTestableClass(String sdk, String comment, Class<?> clazz) {
        if (clazz == null) return;
        dynamicClassMap.put(clazz, new DynamicClassInfo(sdk, comment));
        // 同一类只保留一个 classId：重复注册或更换 sdk 时先清掉旧记录
        classMap.entrySet().removeIf(entry -> clazz.equals(entry.getValue()));
        classMap.put(generateId(getClassTestAbleSdkName(clazz), clazz.getName()), clazz);
    }

    @Override
    public TestResponse getAllTestableClassNames() {
        if (classMap.isEmpty()) {
            return new TestResponse.NotExist();
        }

        List<ClassWrapper> list = new ArrayList<>();

        for (String key : classMap.keySet()) {
            Class<?> clazz = classMap.get(key);
            if (clazz != null) {
                String sdkName = getClassTestAbleSdkName(clazz), name = clazz.getName();
                list.add(new ClassWrapper(key, sdkName, clazz.getSimpleName(), name, getClassTestAbleComment(clazz)));
            }
        }


        return new TestResponse.Success(list);
    }

    @Override
    public TestResponse getTestableClassAllConstructors(String classId) {
        Class<?> clazz = classMap.get(classId);
        if (clazz != null) {

            Method[] methods = clazz.getDeclaredMethods();

            List<ConstructorWrapper> constructorWrappers = new ArrayList<>();

            for (Method method : methods) {
                TestAble testAble = method.getAnnotation(TestAble.class);
                if (testAble != null && testAble.initialization()) {
                    String constructorId = generateId(decrypt(classId), method.getName());
                    methodMap.put(constructorId, method);
                    methodClassAssociationMap.put(constructorId, classId);

                    ConstructorWrapper constructorWrapper = new ConstructorWrapper(constructorId, method.getName(), testAble.comment());
                    constructorWrapper.setParamWrappers(getParamWrappers(method.getParameters()));
                    constructorWrappers.add(constructorWrapper);
                }
            }

            boolean dynamic = dynamicClassMap.containsKey(clazz);
            Constructor<?>[] constructors = clazz.getDeclaredConstructors();
            for (int i = 0; i < constructors.length; ++i) {
                Constructor<?> constructor = constructors[i];
                TestAble testAble = constructor.getAnnotation(TestAble.class);
                // 动态注册的类：所有 public 构造方法均可作为初始化方法，无需注解
                if ((dynamic && Modifier.isPublic(constructor.getModifiers())) || (testAble != null && testAble.initialization())) {
                    String constructorId = generateId(decrypt(classId), constructor.getName(), String.valueOf(i));
                    constructorMap.put(constructorId, constructor);
                    methodClassAssociationMap.put(constructorId, classId);

                    ConstructorWrapper constructorWrapper = new ConstructorWrapper(constructorId, constructor.getName(), testAble == null ? "" : testAble.comment());
                    constructorWrapper.setParamWrappers(getParamWrappers(constructor.getParameters()));
                    constructorWrappers.add(constructorWrapper);
                }
            }

            return new TestResponse.Success(constructorWrappers);

        }
        return new TestResponse.NotExist();
    }

    @Override
    public TestResponse getTestableClassAllMethods(String classId) {
        Class<?> clazz = classMap.get(classId);
        if (clazz != null) {
            boolean allMethodTestAble = getClassTestAbleAllMethodTestAble(clazz);

            Method[] methods = clazz.getDeclaredMethods();

            List<MethodWrapper> methodWrapperList = new ArrayList<>();
            for (Method method : methods) {
                TestAble testAble = method.getAnnotation(TestAble.class);
                if ((allMethodTestAble && testAble == null) || (testAble != null && !testAble.initialization())) {
                    String methodId = generateId(decrypt(classId), method.getName(), generateParamsString(method.getParameterTypes()));
                    methodMap.put(methodId, method);
                    methodClassAssociationMap.put(methodId, classId);

                    MethodWrapper methodWrapper = new MethodWrapper(methodId, method.getName(), testAble == null ? "" : testAble.comment(), method.getReturnType().getName(), testAble != null && testAble.unableDeliver());
                    methodWrapper.setParamWrappers(getParamWrappers(method.getParameters()));
                    methodWrapperList.add(methodWrapper);
                }
            }

            return new TestResponse.Success(methodWrapperList);
        }

        return new TestResponse.NotExist();
    }

    @Override
    public TestResponse getTestableClassAllFields(String className) {
//        try {
//            Class<?> clazz = classMap.get(className);
//            if (clazz == null) clazz = Class.forName(className);
//
//            Field[] fields = clazz.getDeclaredFields();
//
//            List<FieldWrapper> fieldWrappers = new ArrayList<>();
//
//            for (Field field : fields)
//                fieldWrappers.add(new FieldWrapper(field.getName(), field.getType().getName(), getFieldTestAbleComment(field), field.getType().isInterface()));
//
//            return new TestResponse.Success(fieldWrappers);
//        } catch (ClassNotFoundException ignore) {
//        }

        return new TestResponse.NotExist();
    }

    @Override
    public TestResponse initClass(long requestId, String methodId, String paramsJson) {

        String classId = methodClassAssociationMap.get(methodId);

        Log.w(TAG, "initClass:" + methodClassAssociationMap.size());

        if (TextUtils.isEmpty(classId) || !classMap.containsKey(classId)) {
            return new TestResponse.NotExist();
        }
        if (classObjectMap.containsKey(classId)) {
            return new TestResponse.Existed();
        }

        Class<?> clazz = classMap.get(classId);

        if (clazz == null) {
            return new TestResponse.Unknown();
        }

        if (TextUtils.isEmpty(paramsJson)) paramsJson = "[]";

        String[] paramsString;
        try {
            paramsString = gson.fromJson(paramsJson, String[].class);
        } catch (JsonSyntaxException e) {
            e.printStackTrace();
            return new TestResponse.ParamError();
        }

        if (paramsString == null) return new TestResponse.ParamError();

        try {
            if (constructorMap.containsKey(methodId)) {
                Constructor<?> constructor = constructorMap.get(methodId);

                if (constructor != null) {
                    constructor.setAccessible(true);
                    Object[] params = generateObjectsByParamWrappers(requestId, methodId, constructor.getParameters(), paramsString);
                    Object object = constructor.newInstance(params);
                    classObjectMap.put(classId, object);
                    return new TestResponse.Success(classId);
                }

            } else if (methodMap.containsKey(methodId)) {
                Method method = methodMap.get(methodId);
                if (method != null) {
                    method.setAccessible(true);
                    Object[] params = generateObjectsByParamWrappers(requestId, methodId, method.getParameters(), paramsString);
                    Object object = method.invoke(null, params);

                    classObjectMap.put(classId, object);
                    return new TestResponse.Success(classId);
                }

            }
        } catch (Exception e) {
            return errorResponse(e);
        }

        return new TestResponse.Unknown();
    }

    @Override
    public TestResponse invokeClassMethod(long requestId, String methodId, String paramsJson) {

        String classId = methodClassAssociationMap.get(methodId);

        if (TextUtils.isEmpty(classId) || !classMap.containsKey(classId)) {
            return new TestResponse.NotExist();
        }

        Class<?> clazz = classMap.get(classId);

        if (clazz == null) {
            return new TestResponse.Unknown();
        }

        if (TextUtils.isEmpty(paramsJson)) paramsJson = "[]";

        String[] paramsString;
        try {
            paramsString = gson.fromJson(paramsJson, String[].class);
        } catch (JsonSyntaxException e) {
            e.printStackTrace();
            return new TestResponse.ParamError();
        }

        if (paramsString == null) return new TestResponse.ParamError();

        Method method = methodMap.get(methodId);
        Object object = classObjectMap.get(classId);

        try {
            if (object != null && method != null) {
                TestAble testAble = method.getAnnotation(TestAble.class);

                method.setAccessible(true);
                Object[] params = generateObjectsByParamWrappers(requestId, methodId, method.getParameters(), paramsString);

                Object returnObject;

                if (testAble != null && testAble.mainThread()) {
                    Future<Object> future = mainThreadExecutorService.submit(() -> method.invoke(object, params));
                    returnObject = future.get();
                } else {
                    returnObject = method.invoke(object, params);
                }

                String objectId = generateId(decrypt(methodId), String.valueOf(System.currentTimeMillis()));

                if (testAble != null && testAble.unableDeliver()) {
                    if (!isAlreadyKnowUnableDeliver(method.getReturnType())) {
                        unableDeliverObjectMap.put(objectId, returnObject);
                    }

                    return new TestResponse.Success(objectId);
                } else {
                    if (isAlreadyKnowUnableDeliver(method.getReturnType())) {
                        return new TestResponse.Success(objectId);
                    }
                    return new TestResponse.Success(returnObject);
                }

            }
        } catch (Exception e) {
            return errorResponse(e);
        }

        return new TestResponse.Unknown();
    }


    @Override
    public TestResponse invokeCallReturn(String callbackId, String paramsJson) {
        Thread thread = returnThreadMap.remove(callbackId);

        if (thread != null) {
            returnValueMap.put(callbackId, paramsJson);
            LockSupport.unpark(thread);
            return new TestResponse.Success(callbackId);
        }

        return new TestResponse.Unknown();
    }


    /**
     * 记录所有TestAble的Class
     */
    private void analysisClass(String className) {
        String regExp = ".[\\w.]+(?<!R)$";//正则，以包名开头，只包括点、字母和数字，不以R结尾
        if (className.matches(regExp)) {
            try {
                Class<?> clazz = Class.forName(className);
                TestAbleClass testAble = clazz.getAnnotation(TestAbleClass.class);
                if (testAble != null) {
                    String sdkName = getClassTestAbleSdkName(clazz), name = clazz.getName();
                    classMap.put(generateId(sdkName, name), clazz);
                }
            } catch (Throwable ignore) {
            }
        }
    }

    private String getClassTestAbleSdkName(Class<?> clazz) {
        TestAbleClass testAble = clazz.getAnnotation(TestAbleClass.class);
        if (testAble != null) {
            return testAble.sdk();
        }
        DynamicClassInfo dynamicClassInfo = dynamicClassMap.get(clazz);
        return dynamicClassInfo == null || dynamicClassInfo.sdk == null ? "" : dynamicClassInfo.sdk;
    }

    private String getClassTestAbleComment(Class<?> clazz) {
        TestAbleClass testAble = clazz.getAnnotation(TestAbleClass.class);
        if (testAble != null) {
            return testAble.comment();
        }
        DynamicClassInfo dynamicClassInfo = dynamicClassMap.get(clazz);
        return dynamicClassInfo == null || dynamicClassInfo.comment == null ? "" : dynamicClassInfo.comment;
    }

    private boolean getClassTestAbleAllMethodTestAble(Class<?> clazz) {
        TestAbleClass testAble = clazz.getAnnotation(TestAbleClass.class);
        if (testAble != null) {
            return testAble.allMethodTestAble();
        }
        // 动态注册的类全部声明方法均可测试
        return dynamicClassMap.containsKey(clazz);
    }

    private String getFieldTestAbleComment(Field field) {
        TestAble testAble = field.getAnnotation(TestAble.class);
        if (testAble != null) {
            return testAble.comment();
        }
        return "";
    }

    private ParamWrapper[] getParamWrappers(Parameter[] parameters) {
        return getParamWrappers(parameters, new HashSet<>());
    }

    private ParamWrapper[] getParamWrappers(Parameter[] parameters, Set<Class<?>> interfacePath) {
        ParamWrapper[] paramWrappers = new ParamWrapper[parameters.length];
        for (int i = 0; i < parameters.length; ++i) {
            Parameter parameter = parameters[i];
            TestAble parameterTestAble = parameter.getAnnotation(TestAble.class);
            String comment = "";
            boolean unableDeliver = false;
            if (parameterTestAble != null) {
                comment = parameterTestAble.comment();
                unableDeliver = parameterTestAble.unableDeliver();
            }
            Class<?> paramClass = parameter.getType();
            // List/Map 等数据接口按 Gson 反序列化处理，不作为回调接口生成代理
            boolean interfaceParam = paramClass.isInterface() && !isDataInterface(paramClass);
            paramWrappers[i] = new ParamWrapper(parameter.getName(), paramClass.getName(), comment, interfaceParam, unableDeliver);

            // 接口参数递归描述其方法；addAll(Collection)/putAll(Map) 等自引用层级由路径集合打破，避免无限递归
            if (interfaceParam && interfacePath.add(paramClass)) {
                try {
                    Method[] methods = paramClass.getMethods();
                    List<MethodWrapper> interfaceMethodWrappers = new ArrayList<>();

                    for (Method method : methods) {
                        // Object 声明的方法不参与回调协议
                        if (Object.class.equals(method.getDeclaringClass())) continue;

                        TestAble testAble = method.getAnnotation(TestAble.class);
                        MethodWrapper methodWrapper = new MethodWrapper("", method.getName(), testAble == null ? "" : testAble.comment(), method.getReturnType().getName(), testAble != null && testAble.unableDeliver());
                        methodWrapper.setParamWrappers(getParamWrappers(method.getParameters(), interfacePath));
                        interfaceMethodWrappers.add(methodWrapper);
                    }
                    paramWrappers[i].setInterfaceMethods(interfaceMethodWrappers.toArray(new MethodWrapper[0]));
                } finally {
                    interfacePath.remove(paramClass);
                }
            }

        }
        return paramWrappers;
    }

//    private Class<?>[] generateClassesByParamWrappers(ParamWrapper[] paramWrappers) {
//        if (paramWrappers != null) {
//            Class<?>[] classes = new Class[paramWrappers.length];
//            for (int i = 0; i < paramWrappers.length; ++i) {
//                try {
//                    classes[i] = Class.forName(paramWrappers[i].getType());
//                } catch (ClassNotFoundException e) {
//                    e.printStackTrace();
//                }
//            }
//            return classes;
//        }
//        return new Class<?>[0];
//    }

    private Object[] generateObjectsByParamWrappers(long requestId, String methodId, Parameter[] paramTypes, String[] paramsString) {
        if (paramTypes != null && paramsString != null) {
            Object[] objects = new Object[paramTypes.length];
            for (int i = 0; i < paramTypes.length; ++i) {
                try {
                    Parameter parameter = paramTypes[i];
                    String paramJson = "";
                    if (paramsString.length > i) {
                        paramJson = paramsString[i];
                    }

                    if (parameter != null) {

                        Class<?> paramClass = parameter.getType();
                        TestAble testAble = parameter.getAnnotation(TestAble.class);

                        if (testAble != null && testAble.unableDeliver()) {
                            //TODO 后期如果有多种已知的不可传递的对象类型需要增加
                            if (isAlreadyKnowUnableDeliverContext(paramClass)) {
                                objects[i] = getContext();
                            } else {
                                objects[i] = unableDeliverObjectMap.get(paramJson);
                            }
                        } else {
                            if (paramClass.isInterface() && !isDataInterface(paramClass)) {
                                objects[i] = generateInterfaceObject(requestId, methodId, paramClass, paramJson);
                            } else {
                                if (isAlreadyKnowUnableDeliverContext(paramClass)) {
                                    objects[i] = getContext();
                                } else {
                                    objects[i] = gson.fromJson(paramJson, paramClass);
                                }
                            }

                        }


                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }


            }
            return objects;
        }

        return new Object[0];
    }

    private Object generateInterfaceObject(long requestId, String methodId, Class<?> paramClass, String paramJson) throws IllegalAccessException, InstantiationException {

        Map<String, String> returnJsons = gson.fromJson(paramJson, new TypeToken<Map<String, String>>() {
        }.getType());

        if (returnJsons == null) returnJsons = new HashMap<>();

        Map<String, Boolean> methodReturnMap = new HashMap<>();
        DynamicType.Builder<?> builder = new ByteBuddy().subclass(Object.class).implement(paramClass);

        for (Method childMethod : paramClass.getMethods()) {
            // Object 声明的方法（toString/hashCode/equals 等）不参与回调协议
            if (Object.class.equals(childMethod.getDeclaringClass())) continue;

            boolean returnExist = false;
            String methodName = childMethod.getName();

            Class<?> returnType = childMethod.getReturnType();
            if (Void.TYPE.equals(returnType)) {
                returnExist = true;
                builder = builder.method(ElementMatchers.named(methodName)).intercept(StubMethod.INSTANCE);
            } else {
                String returnJson = returnJsons.get(methodName);
                Object returnValue = null;
                if (returnJson != null) {
                    returnExist = true;
                    returnValue = gson.fromJson(returnJson, returnType);
                }
                // 未预置返回值的方法用类型匹配的零值兜底，保证 stub 始终可生成
                Implementation implementation;
                if (boolean.class.equals(returnType)) {
                    implementation = FixedValue.value(returnValue instanceof Boolean && (Boolean) returnValue);
                } else if (byte.class.equals(returnType)) {
                    implementation = FixedValue.value(returnValue instanceof Byte ? ((Byte) returnValue).byteValue() : (byte) 0);
                } else if (short.class.equals(returnType)) {
                    implementation = FixedValue.value(returnValue instanceof Short ? ((Short) returnValue).shortValue() : (short) 0);
                } else if (char.class.equals(returnType)) {
                    implementation = FixedValue.value(returnValue instanceof Character ? ((Character) returnValue).charValue() : '\u0000');
                } else if (int.class.equals(returnType)) {
                    implementation = FixedValue.value(returnValue instanceof Integer ? ((Integer) returnValue).intValue() : 0);
                } else if (long.class.equals(returnType)) {
                    implementation = FixedValue.value(returnValue instanceof Long ? ((Long) returnValue).longValue() : 0L);
                } else if (float.class.equals(returnType)) {
                    implementation = FixedValue.value(returnValue instanceof Float ? ((Float) returnValue).floatValue() : 0F);
                } else if (double.class.equals(returnType)) {
                    implementation = FixedValue.value(returnValue instanceof Double ? ((Double) returnValue).doubleValue() : 0D);
                } else {
                    implementation = returnValue == null ? FixedValue.nullValue() : FixedValue.value(returnValue);
                }
                builder = builder.method(ElementMatchers.named(methodName)).intercept(implementation);
            }
            methodReturnMap.put(childMethod.getName(), returnExist);
        }

        Object interfaceObject = builder.make().load(paramClass.getClassLoader(), getLoadingStrategy()).getLoaded().newInstance();
        MyInvocationHandler handler = new MyInvocationHandler(requestId, methodId, interfaceObject, methodReturnMap);

        return Proxy.newProxyInstance(paramClass.getClassLoader(), new Class[]{paramClass}, handler);

    }

    private AndroidClassLoadingStrategy getLoadingStrategy() {
        if (loadingStrategy == null) {
            loadingStrategy = new AndroidClassLoadingStrategy.Wrapping(getContext().getCacheDir());
        }
        return loadingStrategy;
    }

    private boolean isAlreadyKnowUnableDeliver(Class<?> clazz) {
        //后期可能有多种已知的不可传递的对象类型
        return isAlreadyKnowUnableDeliverContext(clazz);
    }

    private boolean isAlreadyKnowUnableDeliverContext(Class<?> clazz) {
        return Context.class.isAssignableFrom(clazz);
    }

    private boolean isDataInterface(Class<?> clazz) {
        return List.class.equals(clazz) || Map.class.equals(clazz) || Set.class.equals(clazz) || Collection.class.equals(clazz);
    }

    private final AtomicLong callbackIndex = new AtomicLong();

    private class MyInvocationHandler implements InvocationHandler {
        private final Object target;
        private final long requestId;
        private final String methodId;
        private final Map<String, Boolean> methodReturnMap;

        public MyInvocationHandler(long requestId, String methodId, Object target, Map<String, Boolean> methodReturnMap) {
            this.target = target;
            this.requestId = requestId;
            this.methodId = methodId;
            this.methodReturnMap = methodReturnMap;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            // Object 声明的方法直接透传，避免 toString/hashCode/equals 触发回调协议
            if (Object.class.equals(method.getDeclaringClass())) {
                return method.invoke(target, args);
            }

            Boolean returnExist = methodReturnMap.get(method.getName());
            if (returnExist == null) {
                return method.invoke(target, args);
            }

            String callbackId = generateId(decrypt(methodId), method.getName(), String.valueOf(callbackIndex.incrementAndGet()));

            for (TestCallBack testCallBack : getTestCallBacks()) {
                if (testCallBack != null) {
                    testCallBack.onBack(requestId, callbackId, method.getName(), args);
                }
            }

            if (!Void.TYPE.equals(method.getReturnType()) && !returnExist) {
                returnThreadMap.put(callbackId, Thread.currentThread());
                Log.w(TAG, "waiting for client callback return, callbackId:" + callbackId);
                LockSupport.park();
                String returnString = returnValueMap.remove(callbackId);
                return gson.fromJson(returnString, method.getReturnType());
            }

            return method.invoke(target, args);
        }
    }

    private TestResponse errorResponse(Exception e) {
        e.printStackTrace();
        Throwable cause = e;
        while (cause instanceof InvocationTargetException && cause.getCause() != null) {
            cause = cause.getCause();
        }
        return new TestResponse.Error(cause.getMessage() != null ? cause.getMessage() : cause.toString());
    }

    private String generateParamsString(Class<?>[] params) {
        StringBuilder sb = new StringBuilder("(");
        for (int i = 0; i < params.length; i++) {
            sb.append(params[i].getSimpleName());
            if (i < params.length - 1) {
                sb.append(",");
            }
        }
        sb.append(")");
        return sb.toString();
    }

    private String generateId(String... strs) {
        StringBuilder sb = new StringBuilder();
        for (String str : strs) {
            sb.append('^');
            sb.append(str);
        }
        if ('^' == sb.charAt(0)) {
            sb.deleteCharAt(0);
        }

        return encrypt(sb.toString());
    }


    private String encrypt(String id) {
        if (!this.securityAble) return id;
        byte[] messageDigest = md.digest(id.getBytes());
        BigInteger no = new BigInteger(1, messageDigest);
        StringBuilder hashText = new StringBuilder(no.toString(16));
        while (hashText.length() < 32) {
            hashText.insert(0, "0");
        }
        String key = hashText.toString();
        securityMap.put(key, id);
        return key;
    }

    private String decrypt(String value) {
        if (!this.securityAble) return value;
        return securityMap.get(value);
    }


}
