package com.wjjm.vehicle.testprotocol.model;

import java.util.Arrays;

/**
 * 可测试方法的描述（GET_CLASS_METHOD 响应的 data 元素，也用于描述接口方法的元数据）。
 */
public class MethodWrapper {

    String id, name, returnType, comment;

    boolean returnUnableDeliver;

    ParamWrapper[] paramWrappers;

    public MethodWrapper(String id, String name, String comment, String returnType, boolean returnUnableDeliver) {
        this.id = id;
        this.name = name;
        this.comment = comment;
        this.returnType = returnType;
        this.returnUnableDeliver = returnUnableDeliver;
    }

    public void setParamWrappers(ParamWrapper[] paramWrappers) {
        this.paramWrappers = paramWrappers;
    }

    public String getId() {
        return id;
    }

    @Override
    public String toString() {
        return "MethodWrapper{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", returnType='" + returnType + '\'' +
                ", comment='" + comment + '\'' +
                ", returnUnableDeliver=" + returnUnableDeliver +
                ", paramWrappers=" + Arrays.toString(paramWrappers) +
                '}';
    }
}
