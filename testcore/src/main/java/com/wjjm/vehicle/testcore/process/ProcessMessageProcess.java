package com.wjjm.vehicle.testcore.process;

import com.wjjm.vehicle.process.LockSupportProcess;
import com.wjjm.vehicle.testcore.LogManager;
import com.wjjm.vehicle.testcore.process.context.TestContext;
import com.wjjm.vehicle.testprotocol.MessageChildWrapper;
import com.wjjm.vehicle.testprotocol.MessageType;
import com.wjjm.vehicle.testprotocol.MessageWrapper;
import com.wjjm.vehicle.testprotocol.TestResponse;

import java.util.Optional;

public class ProcessMessageProcess extends LockSupportProcess<String, MessageWrapper, Optional<Void>, TestContext> {

    private final String TAG = getClass().getSimpleName();

    private TestResponse response = null;

    @Override
    protected void onStart(Optional<Void> optional) {
        LogManager.w("ProcessMessageProcess onStart");
        setNoInputAutoFinish(true);
    }

    @Override
    protected void onStop() {
        LogManager.w("ProcessMessageProcess onStop");
    }

    @Override
    protected void onException(Throwable throwable) {
        LogManager.w("ProcessMessageProcess onException:" + throwable);
        if (throwable != null) throwable.printStackTrace();
    }


    @Override
    protected void onInput(String context) {

        MessageWrapper request = null;
        MessageChildWrapper requestData = null;
        try {
            request = getPContext().getGson().fromJson(context, MessageWrapper.class);
            if (request != null) {
                requestData = getPContext().getGson().fromJson(request.getData(), MessageChildWrapper.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (request == null) {
            MessageWrapper errorMessageWrapper = new MessageWrapper(0, MessageType.GET_ALL_CLASS);
            errorMessageWrapper.setData(getPContext().getGson().toJson(new TestResponse.ParamError()));
            output(errorMessageWrapper);
            return;
        }

        switch (request.getType()) {
            case MessageType.GET_ALL_CLASS:
                response = getPContext().getTest().getAllTestableClassNames();
                break;
            case MessageType.GET_CLASS_METHOD:
                if (requestData != null) {
                    response = getPContext().getTest().getTestableClassAllMethods(requestData.getId());
                }
                break;
            case MessageType.GET_CLASS_CONSTRUCTOR:
                if (requestData != null) {
                    response = getPContext().getTest().getTestableClassAllConstructors(requestData.getId());
                }
                break;
            case MessageType.EXECUTE_INIT:
                if (requestData != null) {
                    response = getPContext().getTest().initClass(request.getId(), requestData.getId(), requestData.getData());
                }
                break;
            case MessageType.EXECUTE_METHOD:
                if (requestData != null) {
                    response = getPContext().getTest().invokeClassMethod(request.getId(), requestData.getId(), requestData.getData());
                }
                break;
            case MessageType.CALLBACK_RETURN:
                if (requestData != null) {
                    response = getPContext().getTest().invokeCallReturn(requestData.getId(), requestData.getData());
                }
                break;
            case MessageType.CALLBACK:

                break;

        }
        output(convertTestResponseToMessageWrapper(request, response == null ? new TestResponse.Unknown() : response));

        response = null;
    }

    private MessageWrapper convertTestResponseToMessageWrapper(MessageWrapper request, TestResponse testResponse) {
        if (testResponse != null) {
            MessageWrapper messageWrapper = new MessageWrapper(request.getId(), request.getType());
            messageWrapper.setData(getPContext().getGson().toJson(testResponse));
            return messageWrapper;
        }
        return null;
    }


}
