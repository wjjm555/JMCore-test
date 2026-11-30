package com.wjjm.vehicle.testcore;

import android.content.Context;

import com.wjjm.vehicle.process.Actuator;
import com.wjjm.vehicle.testcore.process.AnalysisAllClassProcess;
import com.wjjm.vehicle.testcore.process.SocketProcess;
import com.wjjm.vehicle.testcore.process.context.TestContext;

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

    private final TestContext rTestContext;

    private final Set<TestConnectListener> connectListeners = new CopyOnWriteArraySet<>();

    private String ip;
    private int port;

    public TestManager(Context context) {
        actuator = new Actuator.Builder().create();
        rTestContext = new TestContext();
        actuator.execute(AnalysisAllClassProcess.class, context.getPackageCodePath(), rTestContext, null);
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
    public void startSocketServer(int port) {
        this.port = port;
        if (myThread == null) {
            myThread = new ServerThread();
            myThread.start();
        }
    }

    @Override
    public void stopSocketServer() {
        try {
            serverSocket.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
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
        try {
            socket.shutdownInput();
            socket.shutdownOutput();
            socket.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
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

                Future<?> future = actuator.submit(SocketProcess.class, socket, rTestContext);
                future.get();
            } catch (Exception e) {
                e.printStackTrace();
            }
            LogManager.w("Client Stopped");
            for (TestConnectListener listener : connectListeners)
                if (listener != null) listener.onServiceStateChange(false);

            myThread = null;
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
                    actuator.execute(SocketProcess.class, client, rTestContext, null);
                }

            } catch (Throwable t) {
                t.printStackTrace();
            }
            LogManager.w("Server Stopped");

            for (TestConnectListener listener : connectListeners)
                if (listener != null) listener.onServiceStateChange(false);

            myThread = null;
        }
    }
}
