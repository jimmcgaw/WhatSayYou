package com.jimmcgaw.whatsayyou.work

import com.jimmcgaw.whatsayyou.data.AudioRecordEntity
import com.jimmcgaw.whatsayyou.data.FakeAudioRecordRepository
import com.jimmcgaw.whatsayyou.data.TranscriptionStatus
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class TranscriptionReconcilerTest {

    private fun record(id: Long, status: TranscriptionStatus) = AudioRecordEntity(
        id = id,
        audioFilePath = "/fake/$id.wav",
        transcript = null,
        transcriptionStatus = status,
        recordedAt = 0,
        lastAccessedAt = 0,
        durationMs = 1_000,
        transcriptionEngine = null,
        language = null,
        title = null,
    )

    @Test
    fun reconcile_enqueuesOnlyPendingAndInProgressRecords() = runTest {
        val records = listOf(
            record(1, TranscriptionStatus.PENDING),
            record(2, TranscriptionStatus.IN_PROGRESS),
            record(3, TranscriptionStatus.COMPLETED),
            record(4, TranscriptionStatus.FAILED),
            record(5, TranscriptionStatus.NO_SPEECH_DETECTED),
        )
        val repository = FakeAudioRecordRepository(records)
        val scheduler = FakeTranscriptionScheduler()

        TranscriptionReconciler(repository, scheduler).reconcile()

        assertEquals(listOf(1L, 2L), scheduler.enqueuedRecordIds.sorted())
    }

    @Test
    fun reconcile_noIncompleteRecords_enqueuesNothing() = runTest {
        val repository = FakeAudioRecordRepository(listOf(record(1, TranscriptionStatus.COMPLETED)))
        val scheduler = FakeTranscriptionScheduler()

        TranscriptionReconciler(repository, scheduler).reconcile()

        assertEquals(emptyList<Long>(), scheduler.enqueuedRecordIds)
    }
}
