package com.wjjm.vehicle.testprotocol;

/**
 * 通讯消息载体。客户端与 Android 端之间的每一次交互都以 MessageWrapper 的 JSON 形式传输。
 * <p>
 * id：消息 ID，客户端自定义（通常为毫秒时间戳），用于将响应与请求配对；<br>
 * type：消息类型，取值见 {@link MessageType}；<br>
 * data：消息内容 JSON 字符串，查询/执行类消息为 {@link MessageChildWrapper}，
 * 响应类消息为 {@link TestResponse}。
 */
public class MessageWrapper {

    private long id;

    private int type;
    private String data;

    public MessageWrapper(long id, int type) {
        this.id = id;
        this.type = type;
    }

    public MessageWrapper(long id, int type, String data) {
        this.id = id;
        this.type = type;
        this.data = data;
    }

    public long getId() {
        return id;
    }

    public int getType() {
        return type;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "MessageWrapper{" +
                "id=" + id +
                ", type=" + type +
                ", data='" + data + '\'' +
                '}';
    }
}
