package com.example.sync

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.CloudSyncManager
import java.util.concurrent.TimeUnit

class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        Log.i(TAG, "WorkManager periodic sync worker triggered.")
        return try {
            val result = CloudSyncManager.syncAll(applicationContext)
            if (result.success) {
                Log.d(TAG, "WorkManager background sync successfully completed.")
                Result.success()
            } else {
                Log.e(TAG, "WorkManager background sync completed with some errors: ${result.message}")
                Result.retry() // Retry if network is unstable/fails
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during background sync processing", e)
            Result.failure()
        }
    }

    companion object {
        private const val TAG = "SyncWorker"
        private const val UNIQUE_WORK_NAME = "PeriodicCloudSyncWork"

        /**
         * Schedules a periodic background sync every 15 minutes under CONNECTED network constraint.
         */
        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            // Minimum interval permitted for periodic work is 15 minutes.
            val syncRequest = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP, // Reuse current scheduling to avoid resetting timers on app launch
                syncRequest
            )
            Log.i(TAG, "Periodic cloud sync scheduled with WorkManager (every 15 min under network-connected constraints).")
        }
    }
}
