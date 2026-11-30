package com.wjjm.vehicle.testapp.test;

import java.util.Arrays;

public class DemoTestClassChild {

    String name;
    int id;
    double[] data;

    public DemoTestClassChild(String name, int id, double[] data) {
        this.name = name;
        this.id = id;
        this.data = data;
    }

    public DemoTestClassChild(String name, int id) {
        this.name = name;
        this.id = id;
    }

    @Override
    public String toString() {
        return "TestClassChild{" +
                "name='" + name + '\'' +
                ", id=" + id +
                ", data=" + Arrays.toString(data) +
                '}';
    }
}
