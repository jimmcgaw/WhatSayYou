package com.jimmcgaw.whatsayyou.data

import kotlinx.coroutines.flow.Flow

interface AudioRecordRepository {
    fun observeAllOrderedByLastAccessed(): Flow<List<AudioRecordEntity>>

    suspend fun addRecording(audioFilePath: String, recordedAt: Long, durationMs: Long): Long

    suspend fun getById(id: Long): AudioRecordEntity?

    suspend fun getIncompleteTranscriptions(): List<AudioRecordEntity>

    suspend fun update(record: AudioRecordEntity)

    suspend fun deleteRecording(id: Long)
}
