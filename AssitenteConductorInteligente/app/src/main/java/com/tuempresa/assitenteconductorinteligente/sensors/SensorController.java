package com.tuempresa.assitenteconductorinteligente.sensors;


import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

import java.util.ArrayDeque;
import java.util.Deque;

import static java.lang.Math.abs;
import static java.lang.Math.min;
import static java.lang.Math.sqrt;

public class SensorController implements SensorEventListener {

    private static SensorController instance;
    private SensorManager sm;
    private final Deque<Float> window = new ArrayDeque<>();
    private static final int MAX_SIZE = 50;

    public static synchronized void init(Context ctx) {
        if (instance == null) {
            instance = new SensorController();
            instance.sm = (SensorManager) ctx.getSystemService(Context.SENSOR_SERVICE);
            Sensor acc = instance.sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            Sensor gyr = instance.sm.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
            if (acc != null) {
                instance.sm.registerListener(instance, acc, SensorManager.SENSOR_DELAY_GAME);
            }
            if (gyr != null) {
                instance.sm.registerListener(instance, gyr, SensorManager.SENSOR_DELAY_GAME);
            }
        }
    }

    public static synchronized void stop(Context ctx) {
        if (instance != null && instance.sm != null) {
            instance.sm.unregisterListener(instance);
            instance.window.clear();
            instance = null;
        }
    }

    @Override
    public void onSensorChanged(SensorEvent e) {
        if (e.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float ax = e.values[0], ay = e.values[1], az = e.values[2];
            float g = SensorManager.GRAVITY_EARTH;
            float mag = (float) (sqrt(ax*ax + ay*ay + az*az) - g);
            window.addLast(abs(mag));
            while (window.size() > MAX_SIZE) window.removeFirst();
        }
        // Puedes complementar con giroscopio si quieres
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { }

    public static double currentHarshScore() {
        if (instance == null || instance.window.isEmpty()) return 0.0;
        float mean = 0f;
        for (Float f : instance.window) mean += f;
        mean /= instance.window.size();

        double var = 0.0;
        for (Float f : instance.window) {
            double d = (f - mean);
            var += d * d;
        }
        var /= instance.window.size();
        return min(1.0, var / 10.0);
    }
}
