package com.wjjm.vehicle.testprotocol.model;

import java.util.Arrays;

/**
 * 可测试初始化方法（构造方法/静态方法）的描述（GET_CLASS_CONSTRUCTOR 响应的 data 元素）。
 */
public class ConstructorWrapper {

    String id, name, comment;

    ParamWrapper[] paramWrappers;

    public ConstructorWrapper(String id, String name, String comment) {
        this.id = id;
        this.name = name;
        this.comment = comment;
    }

    public void setParamWrappers(ParamWrapper[] paramWrappers) {
        this.paramWrappers = paramWrappers;
    }

    public String getId() {
        return id;
    }

    @Override
    public String toString() {
        return "ConstructorWrapper{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", comment='" + comment + '\'' +
                ", paramWrappers=" + Arrays.toString(paramWrappers) +
                '}';
    }
}
