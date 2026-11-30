package com.wjjm.vehicle.testprotocol;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.google.gson.Gson;

import org.junit.Test;

public class TestResponseTest {

    private final Gson gson = new Gson();

    @Test
    public void testCodeValues() {
        assertEquals(0, MessageCode.Success);
        assertEquals(-1, MessageCode.Error);
        assertEquals(-1000, MessageCode.NotExist);
        assertEquals(-1001, MessageCode.Existed);
        assertEquals(-1002, MessageCode.ParamError);
        assertEquals(-10000, MessageCode.Unknown);
    }

    @Test
    public void testSuccess() {
        TestResponse response = new TestResponse.Success("data");
        assertEquals(MessageCode.Success, response.getCode());
        assertEquals("Success", response.getMsg());
        assertEquals("data", response.getData());
    }

    @Test
    public void testError() {
        TestResponse response = new TestResponse.Error("error msg");
        assertEquals(MessageCode.Error, response.getCode());
        assertEquals("error msg", response.getMsg());
        assertNull(response.getData());
    }

    @Test
    public void testUnknown() {
        TestResponse response = new TestResponse.Unknown();
        assertEquals(MessageCode.Unknown, response.getCode());
        assertNull(response.getData());
    }

    @Test
    public void testNotExist() {
        TestResponse response = new TestResponse.NotExist();
        assertEquals(MessageCode.NotExist, response.getCode());
        assertNull(response.getData());
    }

    // 保持与原实现一致：Existed/ParamError 复用 NotExist 的响应码
    @Test
    public void testExistedKeepsOriginalCode() {
        TestResponse response = new TestResponse.Existed();
        assertEquals(MessageCode.NotExist, response.getCode());
    }

    @Test
    public void testParamErrorKeepsOriginalCode() {
        TestResponse response = new TestResponse.ParamError();
        assertEquals(MessageCode.NotExist, response.getCode());
    }

    @Test
    public void testSuccessJsonStructure() {
        TestResponse response = new TestResponse.Success("data");
        String json = gson.toJson(response);
        assertEquals("{\"code\":0,\"msg\":\"Success\",\"data\":\"data\"}", json);
    }
}
