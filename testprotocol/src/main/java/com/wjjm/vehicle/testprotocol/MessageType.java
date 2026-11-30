package com.wjjm.vehicle.testprotocol;

/**
 * 消息类型（MessageWrapper.type）。
 * <p>
 * GET_ALL_CLASS / GET_CLASS_METHOD / GET_CLASS_CONSTRUCTOR 为查询类消息，
 * EXECUTE_INIT / EXECUTE_METHOD 为执行类消息，
 * CALLBACK 由 Android 端主动发往客户端（接口回调），CALLBACK_RETURN 由客户端回传回调返回值。
 * 任何语言的客户端按此协议实现即可与 Android 端 RTest 框架通讯。
 */
public final class MessageType {

    /** 获取所有可测试的类 */
    public static final int GET_ALL_CLASS = 1;
    /** 获取指定类的所有可测试方法 */
    public static final int GET_CLASS_METHOD = 2;
    /** 获取指定类的所有可测试初始化方法（构造方法/静态方法） */
    public static final int GET_CLASS_CONSTRUCTOR = 3;
    /** 执行初始化方法，创建可测试类的实例 */
    public static final int EXECUTE_INIT = 11;
    /** 执行可测试方法 */
    public static final int EXECUTE_METHOD = 12;
    /** Android 端接口回调，data 为 MessageChildWrapper(id=回调ID, name=回调方法名, data=参数JSON数组) */
    public static final int CALLBACK = 21;
    /** 客户端回传回调方法的返回值 */
    public static final int CALLBACK_RETURN = 22;

    private MessageType() {
    }
}
