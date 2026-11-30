package com.wjjm.vehicle.testprotocol;

/**
 * 响应码（TestResponse.code）。
 */
public final class MessageCode {

    /** 成功 */
    public static final int Success = 0;
    /** 执行错误，错误信息在 TestResponse.msg 中 */
    public static final int Error = -1;
    /** 要获取的内容不存在 */
    public static final int NotExist = -1000;
    /** 要创建的对象已存在 */
    public static final int Existed = -1001;
    /** 参数错误 */
    public static final int ParamError = -1002;
    /** 未知错误 */
    public static final int Unknown = -10000;

    private MessageCode() {
    }
}
