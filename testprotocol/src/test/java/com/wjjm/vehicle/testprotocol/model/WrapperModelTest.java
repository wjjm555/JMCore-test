package com.wjjm.vehicle.testprotocol.model;

import static org.junit.Assert.assertEquals;

import com.google.gson.Gson;

import org.junit.Test;

public class WrapperModelTest {

    private final Gson gson = new Gson();

    @Test
    public void testClassWrapperJsonFieldNames() {
        ClassWrapper wrapper = new ClassWrapper("id1", "sdk", "Simple", "com.a.Simple", "comment");
        String json = gson.toJson(wrapper);
        assertEquals("{\"sdkName\":\"sdk\",\"simpleName\":\"Simple\",\"name\":\"com.a.Simple\",\"comment\":\"comment\",\"id\":\"id1\"}", json);

        ClassWrapper parsed = gson.fromJson(json, ClassWrapper.class);
        assertEquals("id1", parsed.getId());
        assertEquals("sdk", parsed.getSdkName());
        assertEquals("Simple", parsed.getSimpleName());
        assertEquals("com.a.Simple", parsed.getName());
        assertEquals("comment", parsed.getComment());
    }

    @Test
    public void testMethodWrapperJsonFieldNames() {
        MethodWrapper wrapper = new MethodWrapper("id1", "method", "comment", "java.lang.String", true);
        wrapper.setParamWrappers(new ParamWrapper[0]);
        String json = gson.toJson(wrapper);
        assertEquals("{\"id\":\"id1\",\"name\":\"method\",\"returnType\":\"java.lang.String\",\"comment\":\"comment\",\"returnUnableDeliver\":true,\"paramWrappers\":[]}", json);

        MethodWrapper parsed = gson.fromJson(json, MethodWrapper.class);
        assertEquals("id1", parsed.getId());
    }

    @Test
    public void testConstructorWrapperJsonFieldNames() {
        ConstructorWrapper wrapper = new ConstructorWrapper("id1", "ctor", "comment");
        wrapper.setParamWrappers(new ParamWrapper[0]);
        String json = gson.toJson(wrapper);
        assertEquals("{\"id\":\"id1\",\"name\":\"ctor\",\"comment\":\"comment\",\"paramWrappers\":[]}", json);

        ConstructorWrapper parsed = gson.fromJson(json, ConstructorWrapper.class);
        assertEquals("id1", parsed.getId());
    }

    @Test
    public void testParamWrapperJsonFieldNames() {
        ParamWrapper wrapper = new ParamWrapper("param", "com.a.Listener", "comment", true, false);
        String json = gson.toJson(wrapper);
        // Gson 默认不序列化 null 字段：data/interfaceMethods 未赋值时不出现在 JSON 中
        assertEquals("{\"name\":\"param\",\"type\":\"com.a.Listener\",\"comment\":\"comment\",\"isInterface\":true,\"unableDeliver\":false}", json);

        ParamWrapper parsed = gson.fromJson(json, ParamWrapper.class);
        assertEquals("com.a.Listener", parsed.getType());
        assertEquals(true, parsed.isInterface());
    }

    @Test
    public void testFieldWrapperJsonFieldNames() {
        FieldWrapper wrapper = new FieldWrapper("field", "java.lang.String", "comment", false);
        String json = gson.toJson(wrapper);
        assertEquals("{\"name\":\"field\",\"type\":\"java.lang.String\",\"comment\":\"comment\",\"isInterface\":false}", json);
    }

    @Test
    public void testParamWrapperWithInterfaceMethods() {
        ParamWrapper wrapper = new ParamWrapper("listener", "com.a.Listener", "", true, false);
        MethodWrapper method = new MethodWrapper("", "onTest", "", "int", false);
        method.setParamWrappers(new ParamWrapper[0]);
        wrapper.setInterfaceMethods(new MethodWrapper[]{method});

        String json = gson.toJson(wrapper);
        ParamWrapper parsed = gson.fromJson(json, ParamWrapper.class);
        assertEquals(1, parsed.interfaceMethods.length);
        assertEquals("onTest", parsed.interfaceMethods[0].name);
    }
}
