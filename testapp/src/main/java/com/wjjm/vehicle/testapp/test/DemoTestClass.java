package com.wjjm.vehicle.testapp.test;

import androidx.annotation.NonNull;

public class DemoTestClass {

    final long id = System.currentTimeMillis();

    public long getId() {
        return id;
    }

    @NonNull
    @Override
    public String toString() {
        return "TestClass{" +
                "id=" + id +
                '}';
    }
}
