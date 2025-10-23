package com.tuempresa.assitenteconductorinteligente.sys;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.lifecycle.LifecycleService;

import com.tuempresa.assitenteconductorinteligente.MainActivity;
import com.tuempresa.assitenteconductorinteligente.R;
import com.tuempresa.assitenteconductorinteligente.ml.FaceAnalyzer;
import com.tuempresa.assitenteconductorinteligente.net.TelemetrySocket;
import com.tuempresa.assitenteconductorinteligente.sensors.SensorController;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Servicio principal del Asistente de Conducción Inteligente.
 * Analiza sensores y rostro en segundo plano, mostrando alertas
 * en caso de somnolencia o conducción brusca.
 */
public class DriveForegroundService extends LifecycleService {

    private static final String CHANNEL_ID = "drive_assistant";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private ExecutorService executor;

    // Tarea periódica: cada 2.5 segundos revisa el estado del conductor
    private final Runnable periodicTask = new Runnable() {
        @Override
        public void run() {
            executor.submit(() -> {
                boolean drowsy = FaceAnalyzer.isDrowsy();
                double harsh = SensorController.currentHarshScore();

                if (drowsy || harsh > 0.7) {
                    notifyEvent(drowsy, harsh);
                    TelemetrySocket.sendEvent(drowsy, harsh);
                }
            });
            handler.postDelayed(this, 2500); // cada 2.5 segundos
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();

        Log.d("SmartDrive", "Servicio de conducción iniciado.");

        executor = Executors.newFixedThreadPool(2);

        // Iniciar el servicio en primer plano con una notificación inicial
        startForeground(1, buildNotification("Asistente activo"));

        // Iniciar sensores
        SensorController.init(this);

        // Iniciar cámara con la vista del MainActivity
        try {
            FaceAnalyzer.start(this, this, MainActivity.getPreviewStatic());
        } catch (Exception e) {
            Log.e("SmartDrive", "Error al iniciar cámara: " + e.getMessage());
        }

        // Conectar al WebSocket
        TelemetrySocket.connect("wss://echo.websocket.org"); // Puedes cambiar por tu servidor

        // Iniciar tarea periódica
        handler.post(periodicTask);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        Log.d("SmartDrive", "Servicio detenido.");

        handler.removeCallbacksAndMessages(null);
        if (executor != null) executor.shutdownNow();

        FaceAnalyzer.stop();
        SensorController.stop(this);
        TelemetrySocket.disconnect();

        Toast.makeText(getApplicationContext(), "Asistente detenido", Toast.LENGTH_SHORT).show();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        super.onBind(intent);
        return null;
    }

    /**
     * Crea una notificación persistente del servicio.
     */
    private Notification buildNotification(String text) {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Asistente de Conducción",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Notificaciones del asistente de conducción");
            nm.createNotificationChannel(channel);
        }

        PendingIntent pi = PendingIntent.getActivity(
                this, 0,
                new Intent(this, MainActivity.class),
                Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0
        );

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Asistente de Conducción")
                .setContentText(text)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentIntent(pi)
                .setOngoing(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();
    }

    /**
     * Envía una alerta al detectar somnolencia o conducción brusca.
     * Incluye sonido, vibración y Toast visual.
     */
    private void notifyEvent(boolean drowsy, double harsh) {
        String msg;
        if (drowsy) {
            msg = "⚠️ Somnolencia detectada. ¡Toma un descanso!";
        } else {
            msg = "⚠️ Conducción brusca detectada. Conduce con suavidad.";
        }

        Log.d("SmartDrive", "ALERTA: " + msg);

        Notification n = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Asistente de Conducción")
                .setContentText(msg)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL) // sonido + vibración + luces
                .build();

        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        nm.notify((int) System.currentTimeMillis(), n);

        // Mostrar un Toast visual
        new Handler(Looper.getMainLooper()).post(() ->
                Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_LONG).show());
    }
}
