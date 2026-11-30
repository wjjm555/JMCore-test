package com.wjjm.vehicle.testcore.process.context;

import com.google.gson.Gson;
import com.wjjm.vehicle.process.PContext;
import com.wjjm.vehicle.testcore.Test;
import com.wjjm.vehicle.testcore.TestImp;

public class TestContext extends PContext {

    private final Test test;

    private final Gson gson;

    public TestContext() {
        this.gson = new Gson();
        this.test = new TestImp();
    }

    public Test getTest() {
        return test;
    }

    public Gson getGson() {
        return gson;
    }
}
