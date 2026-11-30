package com.wjjm.vehicle.testprotocol;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.google.gson.Gson;

import org.junit.Test;

public class MessageWrapperTest {

    private final Gson gson = new Gson();

    @Test
    public void testConstructor() {
        MessageWrapper wrapper = new MessageWrapper(1L, MessageType.GET_ALL_CLASS);
        assertEquals(1L, wrapper.getId());
        assertEquals(MessageType.GET_ALL_CLASS, wrapper.getType());
        assertNull(wrapper.getData());
    }

    @Test
    public void testConstructorWithData() {
        MessageWrapper wrapper = new MessageWrapper(2L, MessageType.EXECUTE_METHOD, "{}");
        assertEquals(2L, wrapper.getId());
        assertEquals(MessageType.EXECUTE_METHOD, wrapper.getType());
        assertEquals("{}", wrapper.getData());
    }

    @Test
    public void testSetData() {
        MessageWrapper wrapper = new MessageWrapper(3L, MessageType.CALLBACK);
        wrapper.setData("data");
        assertEquals("data", wrapper.getData());
    }

    @Test
    public void testJsonFieldNames() {
        MessageWrapper wrapper = new MessageWrapper(4L, MessageType.GET_CLASS_METHOD, "child");
        String json = gson.toJson(wrapper);
        assertEquals("{\"id\":4,\"type\":2,\"data\":\"child\"}", json);

        MessageWrapper parsed = gson.fromJson(json, MessageWrapper.class);
        assertEquals(4L, parsed.getId());
        assertEquals(MessageType.GET_CLASS_METHOD, parsed.getType());
        assertEquals("child", parsed.getData());
    }

    @Test
    public void testMessageChildWrapperJsonFieldNames() {
        MessageChildWrapper wrapper = new MessageChildWrapper("id1", "name1", "data1");
        String json = gson.toJson(wrapper);
        assertEquals("{\"id\":\"id1\",\"name\":\"name1\",\"data\":\"data1\"}", json);

        MessageChildWrapper parsed = gson.fromJson(json, MessageChildWrapper.class);
        assertEquals("id1", parsed.getId());
        assertEquals("data1", parsed.getData());
    }

    @Test
    public void testMessageTypeValues() {
        assertEquals(1, MessageType.GET_ALL_CLASS);
        assertEquals(2, MessageType.GET_CLASS_METHOD);
        assertEquals(3, MessageType.GET_CLASS_CONSTRUCTOR);
        assertEquals(11, MessageType.EXECUTE_INIT);
        assertEquals(12, MessageType.EXECUTE_METHOD);
        assertEquals(21, MessageType.CALLBACK);
        assertEquals(22, MessageType.CALLBACK_RETURN);
    }
}
