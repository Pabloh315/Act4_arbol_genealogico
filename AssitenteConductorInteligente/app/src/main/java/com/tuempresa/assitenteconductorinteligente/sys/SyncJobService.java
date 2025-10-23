package com.tuempresa.assitenteconductorinteligente.sys;


import android.app.job.JobParameters;
import android.app.job.JobService;
import android.util.Log;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SyncJobService extends JobService {

    private ExecutorService exec;

    @Override
    public boolean onStartJob(JobParameters params) {
        exec = Executors.newSingleThreadExecutor();
        exec.execute(() -> {
            // Subir logs, limpiar cachés, verificación de estado, etc.
            Log.d("SmartDrive", "SyncJobService ejecutado");
            jobFinished(params, false);
        });
        return true; // trabajo aún corriendo
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        if (exec != null) exec.shutdownNow();
        return false;
    }
}
