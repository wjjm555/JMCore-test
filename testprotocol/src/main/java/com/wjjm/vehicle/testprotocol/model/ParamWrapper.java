package com.wjjm.vehicle.testprotocol.model;

import java.util.Arrays;

/**
 * 方法参数的描述（MethodWrapper/ConstructorWrapper 的 paramWrappers 元素）。
 * <p>
 * isInterface 为 true 时参数是接口类型，客户端通过 interfaceMethods 得知接口方法，
 * 调用时 Android 端会动态生成接口实现并把调用转发给客户端（CALLBACK 消息）。
 */
public class ParamWrapper {
    String name, type, comment, data;
    boolean isInterface, unableDeliver;
    MethodWrapper[] interfaceMethods;

    public ParamWrapper(String name, String type, String comment, boolean isInterface, boolean unableDeliver) {
        this.name = name;
        this.type = type;
        this.comment = comment;
        this.isInterface = isInterface;
        this.unableDeliver = unableDeliver;
    }

    public String getType() {
        return type;
    }

    public String getData() {
        return data;
    }

    public boolean isInterface() {
        return isInterface;
    }

    public void setInterfaceMethods(MethodWrapper[] interfaceMethods) {
        this.interfaceMethods = interfaceMethods;
    }

    @Override
    public String toString() {
        return "ParamWrapper{" +
                "name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", comment='" + comment + '\'' +
                ", data='" + data + '\'' +
                ", isInterface=" + isInterface +
                ", unableDeliver=" + unableDeliver +
                ", interfaceMethods=" + Arrays.toString(interfaceMethods) +
                '}';
    }
}
