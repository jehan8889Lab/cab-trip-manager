package com.cabtrip.manager

import android.app.Application
import com.cabtrip.manager.data.local.AppDatabase
import com.cabtrip.manager.data.repository.CabTripRepository
import com.cabtrip.manager.worker.ExpiryReminderWorker

class CabTripApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: CabTripRepository by lazy { CabTripRepository(database) }

    override fun onCreate() {
        super.onCreate()
        ExpiryReminderWorker.schedule(this)
    }
}
