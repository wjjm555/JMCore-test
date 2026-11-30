package com.wjjm.vehicle.testapp.process;

import android.util.Log;

import com.wjjm.vehicle.process.PContext;
import com.wjjm.vehicle.process.Process;

import java.util.Optional;

public class TestProcess extends Process<String, String, Optional<Void>, PContext> {

    @Override
    protected void onStart(Optional<Void> voidOptional) {
        Log.w("TestProcess", "onStart");
        setNoInputAutoFinish(true);
    }

    @Override
    protected void onStop() {
        Log.w("TestProcess", "onStop");
    }

    @Override
    protected void onInput(String s) {
        Log.w("TestProcess", "onInput:"+Thread.currentThread());

        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        output("s");
    }
}
