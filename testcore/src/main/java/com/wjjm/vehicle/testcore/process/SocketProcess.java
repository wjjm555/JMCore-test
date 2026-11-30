package com.wjjm.vehicle.testcore.process;

import com.wjjm.vehicle.process.Process;
import com.wjjm.vehicle.process.enums.LaunchMode;
import com.wjjm.vehicle.testcore.LogManager;
import com.wjjm.vehicle.testcore.process.context.TestContext;
import com.wjjm.vehicle.testprotocol.FrameCodec;
import com.wjjm.vehicle.testprotocol.MessageChildWrapper;
import com.wjjm.vehicle.testprotocol.MessageType;
import com.wjjm.vehicle.testprotocol.MessageWrapper;
import com.wjjm.vehicle.testprotocol.TestResponse;

import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;
import java.util.Optional;

public class SocketProcess extends Process<InputStream, Optional<Void>, Socket, TestContext> implements TestCallBack {

    private final String TAG = getClass().getSimpleName();

    private Socket socket;

    @Override
    protected LaunchMode getLaunchMode() {
        return LaunchMode.Single;
    }

    @Override
    protected void onStart(Socket socket) {
        LogManager.w("onStart:" + socket);
        getPContext().getTest().addTestCallBack(this);
        this.socket = socket;

        try {
            input(socket.getInputStream());
        } catch (IOException e) {
            e.printStackTrace();
            finish();
        }


    }

    @Override
    protected void onStop() {
        LogManager.w("SocketProcess onStop");
        getPContext().getTest().removeTestCallBack(this);
    }

    @Override
    protected void onException(Throwable throwable) {
        LogManager.w("SocketProcess onException:" + throwable);
        if (throwable != null) throwable.printStackTrace();
    }

    @Override
    protected void onInput(InputStream inputStream) {
        try {
            String context;
            while ((context = FrameCodec.readFrame(inputStream)) != null) {
                LogManager.w("readContext:" + context);

                execute(ProcessMessageProcess.class, Optional.empty(), getPContext(), output -> {
                    LogManager.w("onOutput:" + output);
                    write(output);
                }, context);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        finish();
    }

    @Override
    public void onBack(long requestId, String callbackId, String callbackName, Object[] args) {
        MessageWrapper messageWrapper = new MessageWrapper(requestId, MessageType.CALLBACK);
        messageWrapper.setData(getPContext().getGson().toJson(new TestResponse.Success(new MessageChildWrapper(callbackId, callbackName, getPContext().getGson().toJson(args)))));
        write(messageWrapper);
    }

    private final Object writeLock = new Object();

    private void write(MessageWrapper messageWrapper) {
        if (socket != null && getPContext() != null) {
            // onInput 响应线程与 onBack 回调线程可能并发写帧，必须串行化避免帧字节交错
            synchronized (writeLock) {
                try {
                    String data = getPContext().getGson().toJson(messageWrapper);
                    FrameCodec.writeFrame(socket.getOutputStream(), data);
                } catch (IOException e) {
                    e.printStackTrace();
                    finish();
                }
            }
        }
    }
}
