package com.jimmcgaw.whatsayyou.work

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WorkManagerTranscriptionSchedulerTest {

    private lateinit var workManager: WorkManager

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        workManager = WorkManager.getInstance(context)
    }

    @Test
    fun enqueueTranscription_calledTwiceForSameRecord_onlyKeepsOneWorkItem() {
        val scheduler = WorkManagerTranscriptionScheduler(workManager)

        scheduler.enqueueTranscription(recordId = 42L)
        scheduler.enqueueTranscription(recordId = 42L)

        val workInfos = workManager.getWorkInfosForUniqueWork("transcription-42").get()
        assertEquals(1, workInfos.size)
        assert(workInfos.single().state != WorkInfo.State.CANCELLED)
    }

    @Test
    fun enqueueTranscription_differentRecords_scheduledIndependently() {
        val scheduler = WorkManagerTranscriptionScheduler(workManager)

        scheduler.enqueueTranscription(recordId = 1L)
        scheduler.enqueueTranscription(recordId = 2L)

        assertEquals(1, workManager.getWorkInfosForUniqueWork("transcription-1").get().size)
        assertEquals(1, workManager.getWorkInfosForUniqueWork("transcription-2").get().size)
    }
}
