package com.wjjm.vehicle.testprotocol.model;

/**
 * 可测试类的描述（GET_ALL_CLASS 响应的 data 元素）。
 */
public class ClassWrapper {

    String sdkName, simpleName, name, comment, id;

    public ClassWrapper(String id, String sdkName, String simpleName, String name, String comment) {
        this.id = id;
        this.sdkName = sdkName;
        this.simpleName = simpleName;
        this.name = name;
        this.comment = comment;
    }

    public String getId() {
        return id;
    }

    public String getSdkName() {
        return sdkName;
    }

    public void setSdkName(String sdkName) {
        this.sdkName = sdkName;
    }

    public String getSimpleName() {
        return simpleName;
    }

    public void setSimpleName(String simpleName) {
        this.simpleName = simpleName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "ClassWrapper{" +
                "sdkName='" + sdkName + '\'' +
                ", simpleName='" + simpleName + '\'' +
                ", name='" + name + '\'' +
                ", comment='" + comment + '\'' +
                ", id='" + id + '\'' +
                '}';
    }
}
