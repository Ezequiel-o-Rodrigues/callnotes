package com.callnotes

import android.app.Application
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.callnotes.worker.CallScanWorker
import java.util.concurrent.TimeUnit

class CallNotesApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        schedulePeriodicScan()
    }

    private fun schedulePeriodicScan() {
        val request = PeriodicWorkRequestBuilder<CallScanWorker>(15, TimeUnit.MINUTES)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            CallScanWorker.PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
