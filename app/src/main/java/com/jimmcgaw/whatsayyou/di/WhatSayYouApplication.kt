package com.jimmcgaw.whatsayyou.di

import android.app.Application
import androidx.work.Configuration
import com.jimmcgaw.whatsayyou.work.TranscriptionWorkerFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class WhatSayYouApplication : Application(), Configuration.Provider {

    // WorkManager's androidx.startup initializer runs in a ContentProvider, which executes
    // before Application.onCreate() — so this must be lazy rather than assigned in onCreate(),
    // or workManagerConfiguration below would see it uninitialized.
    val container: AppContainer by lazy { DefaultAppContainer(this) }

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(TranscriptionWorkerFactory(container))
            .build()

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch { container.transcriptionReconciler.reconcile() }
    }
}
