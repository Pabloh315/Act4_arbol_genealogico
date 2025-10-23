package com.tuempresa.assitenteconductorinteligente.sys;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.os.BatteryManager;
import android.util.Log;

import com.tuempresa.assitenteconductorinteligente.net.TelemetrySocket;

public class SystemReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String a = intent.getAction();
        if (a == null) return;

        switch (a) {
            case Intent.ACTION_BATTERY_CHANGED: {
                int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                Log.d("SmartDrive", "Battery level: " + level);
                // Aquí podrías bajar frecuencia si level < 15
                break;
            }
            case ConnectivityManager.CONNECTIVITY_ACTION: {
                // Intentar reconectar WebSocket
                TelemetrySocket.connect("wss://echo.websocket.org"); // cambia por tu WS
                break;
            }
        }
    }
}
