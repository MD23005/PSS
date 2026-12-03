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

import dam.project.pss.sync.workers.ProductoSyncWorker;
import dam.project.pss.sync.workers.UsuarioSyncWorker;

public class SyncWorkManager {

    private static final String UNIQUE_IMMEDIATE_WORK_NAME = "pss_immediate_sync_work";
    private static final String UNIQUE_PERIODIC_WORK_NAME = "pss_periodic_sync_work";

    public static void scheduleImmediateSync(Context context) {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        OneTimeWorkRequest syncRequestUser = new OneTimeWorkRequest.Builder(UsuarioSyncWorker.class)
                .setConstraints(constraints)
                .build();

        OneTimeWorkRequest syncRequestProduct = new OneTimeWorkRequest.Builder(ProductoSyncWorker.class)
                .setConstraints(constraints)
                .build();

        WorkManager.getInstance(context.getApplicationContext())
                .beginUniqueWork(
                        UNIQUE_IMMEDIATE_WORK_NAME,
                        ExistingWorkPolicy.REPLACE,
                        syncRequestUser
                )
                .then(syncRequestProduct)
                .enqueue();
    }

    public static void schedulePeriodicSync(Context context) {
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        PeriodicWorkRequest periodicSyncRequest = new PeriodicWorkRequest.Builder(
                UsuarioSyncWorker.class, 15, TimeUnit.MINUTES)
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
