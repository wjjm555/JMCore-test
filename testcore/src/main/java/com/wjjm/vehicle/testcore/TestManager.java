package com.wjjm.vehicle.testcore;

import android.content.Context;

import com.wjjm.vehicle.process.Actuator;
import com.wjjm.vehicle.testcore.process.AnalysisAllClassProcess;
import com.wjjm.vehicle.testcore.process.SocketProcess;
import com.wjjm.vehicle.testcore.process.context.TestContext;
import com.wjjm.vehicle.testprotocol.FrameCodec;
import com.wjjm.vehicle.testprotocol.MessageType;
import com.wjjm.vehicle.testprotocol.MessageWrapper;
import com.wjjm.vehicle.testprotocol.TestResponse;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.Future;


public class TestManager implements TestInterface {

    private final String TAG = getClass().getSimpleName();

    private ServerSocket serverSocket;

    private Socket socket;

    private Thread myThread;

    private final Actuator actuator;

    private final TestContext testContext;

    private final Set<TestConnectListener> connectListeners = new CopyOnWriteArraySet<>();

    private String ip;
    private int port;

    public TestManager(Context context) {
        actuator = new Actuator.Builder().create();
        testContext = new TestContext();
        actuator.execute(AnalysisAllClassProcess.class, context.getPackageCodePath(), testContext, null);
    }

    @Override
    public void registerTestConnectListener(TestConnectListener listener) {
        connectListeners.add(listener);
    }

    @Override
    public void unregisterTestConnectListener(TestConnectListener listener) {
        connectListeners.remove(listener);
    }

    @Override
    public void addTestableClass(Class<?> clazz) {
        testContext.getTest().addTestableClass(clazz);
    }

    @Override
    public void addTestableClass(String sdk, Class<?> clazz) {
        testContext.getTest().addTestableClass(sdk, clazz);
    }

    @Override
    public void addTestableClass(String sdk, String comment, Class<?> clazz) {
        testContext.getTest().addTestableClass(sdk, comment, clazz);
    }

    @Override
    public void startSocketServer(int port) {
        this.port = port;
        if (myThread == null) {
            myThread = new ServerThread();
            myThread.start();
        }
    }

    @Override
    public void stopSocketServer() {
        if (serverSocket != null) {
            try {
                serverSocket.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        myThread = null;
    }

    @Override
    public void startSocketClient(String ip, int port) {
        this.ip = ip;
        this.port = port;
        if (myThread == null) {
            myThread = new ClientThread();
            myThread.start();
        }
    }

    @Override
    public void stopSocketClient() {
        if (socket != null) {
            try {
                socket.shutdownInput();
                socket.shutdownOutput();
                socket.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        myThread = null;
    }

    class ClientThread extends Thread {
        @Override
        public void run() {
            super.run();
            LogManager.w("Client Running");
            try {
                socket = new Socket(ip, port);
                for (TestConnectListener listener : connectListeners)
                    if (listener != null) listener.onServiceStateChange(true);

                Future<?> future = actuator.submit(SocketProcess.class, socket, testContext);
                future.get();
            } catch (Exception e) {
                e.printStackTrace();
            }
            LogManager.w("Client Stopped");
            for (TestConnectListener listener : connectListeners)
                if (listener != null) listener.onServiceStateChange(false);

            if (myThread == this) myThread = null;
        }
    }

    class ServerThread extends Thread {

        @Override
        public void run() {
            super.run();
            LogManager.w("Server Running");
            try {
                serverSocket = new ServerSocket(port);

                for (TestConnectListener listener : connectListeners)
                    if (listener != null) listener.onServiceStateChange(true);

                while (true) {
                    Socket client = serverSocket.accept();
                    // SocketProcess 为 Single 模式，同一时刻只服务一个客户端；已有连接时拒绝新连接
                    if (actuator.isSingleProcessRunning(SocketProcess.class)) {
                        try {
                            MessageWrapper busyMessageWrapper = new MessageWrapper(System.currentTimeMillis(), MessageType.GET_ALL_CLASS);
                            busyMessageWrapper.setData(testContext.getGson().toJson(new TestResponse.Existed()));
                            FrameCodec.writeFrame(client.getOutputStream(), testContext.getGson().toJson(busyMessageWrapper));
                        } catch (Exception e) {
                            e.printStackTrace();
                        } finally {
                            try {
                                client.close();
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                        continue;
                    }
                    actuator.execute(SocketProcess.class, client, testContext, null);
                }

            } catch (Throwable t) {
                t.printStackTrace();
            }
            LogManager.w("Server Stopped");

            for (TestConnectListener listener : connectListeners)
                if (listener != null) listener.onServiceStateChange(false);

            if (myThread == this) myThread = null;
        }
    }
}
