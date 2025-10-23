package com.tuempresa.assitenteconductorinteligente.net;
import android.util.Log;

import androidx.annotation.Nullable;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

public class TelemetrySocket {

    private static final String TAG = "SmartDrive";
    private static WebSocket ws;
    private static OkHttpClient client;

    public static void connect(String url) {
        try {
            client = new OkHttpClient();
            Request req = new Request.Builder().url(url).build();
            ws = client.newWebSocket(req, new WebSocketListener() {
                @Override
                public void onOpen(WebSocket webSocket, Response response) {
                    Log.d(TAG, "WebSocket abierto");
                }

                @Override
                public void onFailure(WebSocket webSocket, Throwable t, @Nullable Response response) {
                    Log.d(TAG, "WebSocket error: " + t.getMessage());
                }

                @Override
                public void onClosed(WebSocket webSocket, int code, String reason) {
                    Log.d(TAG, "WebSocket cerrado: " + reason);
                }
            });
        } catch (Exception e) {
            Log.d(TAG, "WebSocket connect exception: " + e.getMessage());
        }
    }

    public static void sendEvent(boolean drowsy, double harsh) {
        if (ws == null) return;
        String payload = "{\"ts\":" + System.currentTimeMillis() + ",\"drowsy\":" + drowsy + ",\"harsh\":" + harsh + "}";
        ws.send(payload);
    }

    public static void disconnect() {
        try {
            if (ws != null) ws.close(1000, "bye");
            ws = null;
            if (client != null) client.dispatcher().executorService().shutdown();
            client = null;
        } catch (Exception ignored) {}
    }
}