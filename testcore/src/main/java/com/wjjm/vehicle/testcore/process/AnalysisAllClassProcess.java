package com.wjjm.vehicle.testcore.process;

import com.wjjm.vehicle.process.Process;
import com.wjjm.vehicle.testcore.LogManager;
import com.wjjm.vehicle.testcore.process.context.TestContext;

public class AnalysisAllClassProcess extends Process<String, Boolean, String, TestContext> {

    private final String TAG = getClass().getSimpleName();

    @Override
    protected void onStart(String string) {
        LogManager.w("onStart:" + string);
        setNoInputAutoFinish(true);
        input(string);
    }

    @Override
    protected void onStop() {
        output(true);
    }

    @Override
    protected void onInput(String s) {
        getPContext().getTest().loadDexFile(s);
    }


}
