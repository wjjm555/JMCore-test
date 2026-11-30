package com.wjjm.vehicle.testapp;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.wjjm.vehicle.testapp.manager.IPManager;
import com.wjjm.vehicle.testapp.manager.SPManager;
import com.wjjm.vehicle.testapp.model.connect.BasicInfo;
import com.wjjm.vehicle.testcore.TestConnectListener;


public class MainActivity extends AppCompatActivity implements TestConnectListener {

    private final String TAG = getClass().getSimpleName();

    private EditText ipEditText, portEditText;
    private ImageView stateImageView;
    private Button button;
    private RadioButton asService, asClient;
    private BasicInfo basicInfo;

    private final Gson gson = new Gson();

    private boolean serviceRunning = false;

    private MyService.MyBinder myBinder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ipEditText = findViewById(R.id.ip);
        portEditText = findViewById(R.id.port);
        stateImageView = findViewById(R.id.state);
        button = findViewById(R.id.button);
        asService = findViewById(R.id.as_service);
        asClient = findViewById(R.id.as_client);
        button.setOnClickListener(this::onButtonClick);
        asService.setOnCheckedChangeListener(this::onCheckedChanged);
        asClient.setOnCheckedChangeListener(this::onCheckedChanged);

//        portEditText.setText(String.valueOf(port));

        String basicString = SPManager.readBasic(this);
        basicInfo = gson.fromJson(basicString, BasicInfo.class);

        basicInfo.setServiceIp(IPManager.getIPAddress(this));

        (basicInfo.isService() ? asService : asClient).setChecked(true);

        changeServiceRunningUI();

        Intent bindIntent = new Intent(this, MyService.class);
        bindService(bindIntent, connection, BIND_AUTO_CREATE);
    }

    @Override
    protected void onPause() {
        changeBasicInfo();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unbindService(connection);
    }

    private void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        if (isChecked) {
            changeBasicInfo();
            basicInfo.setService(buttonView == asService);
            changeBasicInfoUI();
        }
    }

    private void onButtonClick(View view) {
        if (myBinder != null)
            if (serviceRunning) {
                if (basicInfo.isService())
                    myBinder.stopSocketServer();
                else
                    myBinder.stopSocketClient();
            } else {
                changeBasicInfo();
                if (basicInfo.isService())
                    myBinder.startSocketServer(basicInfo.getServicePort());
                else
                    myBinder.startSocketClient(basicInfo.getClientIp(), basicInfo.getClientPort());
            }
    }

    private void changeBasicInfo() {
        if (basicInfo.isService()) {
            if (!TextUtils.isEmpty(ipEditText.getText().toString()))
                basicInfo.setServiceIp(ipEditText.getText().toString());
            if (!TextUtils.isEmpty(portEditText.getText().toString()))
                basicInfo.setServicePort(Integer.parseInt(portEditText.getText().toString()));
        } else {
            if (!TextUtils.isEmpty(ipEditText.getText().toString()))
                basicInfo.setClientIp(ipEditText.getText().toString());
            if (!TextUtils.isEmpty(portEditText.getText().toString()))
                basicInfo.setClientPort(Integer.parseInt(portEditText.getText().toString()));
        }
        SPManager.writeBasic(this, gson.toJson(basicInfo));
    }

    private void changeBasicInfoUI() {
        runOnUiThread(() -> {
            if (basicInfo != null) {
                if (basicInfo.isService()) {
                    ipEditText.setText(basicInfo.getServiceIp());
                    ipEditText.setEnabled(false);
                    portEditText.setText(String.valueOf(basicInfo.getServicePort()));
                } else {
                    ipEditText.setText(basicInfo.getClientIp());
                    ipEditText.setEnabled(true);
                    portEditText.setText(String.valueOf(basicInfo.getClientPort()));
                }
            }
        });
    }

    private void changeServiceRunningUI() {
        runOnUiThread(() -> {
            ipEditText.setEnabled(!serviceRunning && !basicInfo.isService());
            portEditText.setEnabled(!serviceRunning);
            asService.setEnabled(!serviceRunning);
            asClient.setEnabled(!serviceRunning);
            button.setText(serviceRunning ? R.string.stop_connect : R.string.start_connect);
            stateImageView.setImageResource(serviceRunning ? R.drawable.shape_state_connected : R.drawable.shape_state_disconnected);
        });
    }

    private final ServiceConnection connection = new ServiceConnection() {

        @Override
        public void onServiceDisconnected(ComponentName name) {
            myBinder = null;
        }

        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            myBinder = (MyService.MyBinder) service;
            myBinder.registerTestConnectListener(MainActivity.this);
        }
    };

    @Override
    public void onServiceStateChange(boolean started) {
        serviceRunning = started;
        runOnUiThread(this::changeServiceRunningUI);
    }

    public boolean testMethod(){
        return  false;
    }

}