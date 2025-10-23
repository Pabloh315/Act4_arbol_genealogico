package com.tuempresa.assitenteconductorinteligente.sys;

import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;

public class JobSchedulerUtil {

    public static void scheduleSyncJob(Context ctx) {
        int jobId = 1001;
        ComponentName comp = new ComponentName(ctx, SyncJobService.class);
        JobInfo info = new JobInfo.Builder(jobId, comp)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setPersisted(true)
                .setPeriodic(12 * 60 * 60 * 1000L) // cada 12 horas
                .build();
        JobScheduler js = (JobScheduler) ctx.getSystemService(Context.JOB_SCHEDULER_SERVICE);
        js.schedule(info);
    }
}
