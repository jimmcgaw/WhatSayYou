package com.jimmcgaw.whatsayyou.work

import com.jimmcgaw.whatsayyou.data.AudioRecordRepository

/**
 * Re-enqueues transcription for any record left `PENDING` or `IN_PROGRESS` from a previous
 * app session (e.g. the process was killed mid-transcription). Safe to call unconditionally on
 * every app start: [TranscriptionScheduler.enqueueTranscription] uses unique work with
 * [androidx.work.ExistingWorkPolicy.KEEP], so re-enqueueing a record WorkManager is already
 * tracking is a no-op.
 */
class TranscriptionReconciler(
    private val repository: AudioRecordRepository,
    private val scheduler: TranscriptionScheduler,
) {
    suspend fun reconcile() {
        repository.getIncompleteTranscriptions().forEach { scheduler.enqueueTranscription(it.id) }
    }
}
