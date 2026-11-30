package com.wjjm.vehicle.testapp.manager;

import android.content.Context;
import android.content.SharedPreferences;

import com.wjjm.vehicle.testcore.LogManager;

public class SPManager {

    private static String Data = "data", Basic = "basic";

    public static String readBasic(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(Data, Context.MODE_PRIVATE);
        return sharedPreferences.getString(Basic, "{}");
    }

    public static void writeBasic(Context context, String data) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(Data, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(Basic, data);
        boolean success = editor.commit();
        LogManager.w("SPManager writeBasic commit:" + success);
    }
}
