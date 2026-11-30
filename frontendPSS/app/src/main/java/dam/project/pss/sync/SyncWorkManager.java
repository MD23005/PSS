package dam.project.pss.sync;

import android.content.Context;

import androidx.work.Constraints;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

import dam.project.pss.sync.workers.VendedorSyncWorker;

public class SyncWorkManager {

    private static final String UNIQUE_IMMEDIATE_WORK_NAME = "pss_immediate_sync_work";
    private static final String UNIQUE_PERIODIC_WORK_NAME = "pss_periodic_sync_work";

    public static void scheduleImmediateSync(Context context) {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        OneTimeWorkRequest syncRequest = new OneTimeWorkRequest.Builder(VendedorSyncWorker.class)
                .setConstraints(constraints)
                .build();

        WorkManager.getInstance(context.getApplicationContext())
                .enqueueUniqueWork(
                        UNIQUE_IMMEDIATE_WORK_NAME,
                        ExistingWorkPolicy.REPLACE,
                        syncRequest
                );
    }

    public static void schedulePeriodicSync(Context context) {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        PeriodicWorkRequest periodicSyncRequest = new PeriodicWorkRequest.Builder(
                VendedorSyncWorker.class, 15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build();

        WorkManager.getInstance(context.getApplicationContext())
                .enqueueUniquePeriodicWork(
                        UNIQUE_PERIODIC_WORK_NAME,
                        ExistingPeriodicWorkPolicy.KEEP,
                        periodicSyncRequest
                );
    }
}
