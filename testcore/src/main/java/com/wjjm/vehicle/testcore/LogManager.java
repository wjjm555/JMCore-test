package com.wjjm.vehicle.testcore;

import android.util.Log;

public class LogManager {

    private static String TAG = "RTest";
    private static final boolean log_able = true;

    public static void i(String msg) {
        if (log_able) Log.i(TAG, msg);
    }

    public static void d(String msg) {
        if (log_able) Log.d(TAG, msg);
    }

    public static void v(String msg) {
        if (log_able) Log.v(TAG, msg);
    }

    public static void w(String msg) {
        if (log_able) Log.w(TAG, msg);
    }

    public static void e(String msg) {
        if (log_able) Log.e(TAG, msg);
    }
}
