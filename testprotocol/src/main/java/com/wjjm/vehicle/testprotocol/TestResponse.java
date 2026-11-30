package com.wjjm.vehicle.testprotocol;

/**
 * 响应载体（MessageWrapper.data 的 JSON 结构）。
 * <p>
 * code：响应码，取值见 {@link MessageCode}；<br>
 * msg：响应描述；<br>
 * data：响应内容（类列表 / 方法列表 / 构造方法列表 / 类 ID / 方法返回值等）。
 */
public abstract class TestResponse {

    final int code;
    final String msg;
    final Object data;

    TestResponse(int code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    public Object getData() {
        return data;
    }

    @Override
    public String toString() {
        return "TestResponse{" +
                "code=" + code +
                ", msg='" + msg + '\'' +
                ", data=" + data +
                '}';
    }

    public static final class Success extends TestResponse {
        public Success(Object data) {
            super(MessageCode.Success, "Success", data);
        }
    }

    public static final class Error extends TestResponse {
        public Error(String msg) {
            super(MessageCode.Error, msg, null);
        }
    }

    public static final class Unknown extends TestResponse {
        public Unknown() {
            super(MessageCode.Unknown, "Unknown Error", null);
        }
    }

    public static final class NotExist extends TestResponse {
        public NotExist() {
            super(MessageCode.NotExist, "The content you want to obtain does not exist", null);
        }
    }

    public static final class Existed extends TestResponse {
        public Existed() {
            super(MessageCode.NotExist, "The object you want to create already exists", null);
        }
    }

    public static final class ParamError extends TestResponse {
        public ParamError() {
            super(MessageCode.NotExist, "Parameter error", null);
        }
    }
}
