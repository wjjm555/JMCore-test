package com.wjjm.vehicle.testprotocol;

/**
 * 查询/执行类消息的内容载体（MessageWrapper.data 的 JSON 结构）。
 * <p>
 * id：类 ID / 方法 ID / 构造方法 ID / 回调 ID；<br>
 * name：方法名（CALLBACK 消息中使用）；<br>
 * data：参数 JSON 数组字符串（EXECUTE_INIT / EXECUTE_METHOD 为参数 JSON 数组，
 * CALLBACK 为回调参数 JSON 数组，CALLBACK_RETURN 为返回值 JSON）。
 */
public class MessageChildWrapper {

    String id, name, data;

    public MessageChildWrapper(String id, String name, String data) {
        this.id = id;
        this.name = name;
        this.data = data;
    }

    public String getId() {
        return id;
    }

    public String getData() {
        return data;
    }
}
