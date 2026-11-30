package com.wjjm.vehicle.testprotocol.model;

/**
 * 字段的描述（保留供后续扩展使用）。
 */
public class FieldWrapper {
    String name, type, comment;
    boolean isInterface;

    public FieldWrapper(String name, String type, String comment, boolean isInterface) {
        this.name = name;
        this.type = type;
        this.comment = comment;
        this.isInterface = isInterface;
    }

    @Override
    public String toString() {
        return "FieldWrapper{" +
                "name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", comment='" + comment + '\'' +
                ", isInterface=" + isInterface +
                '}';
    }
}
