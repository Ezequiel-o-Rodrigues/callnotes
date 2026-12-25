package com.callnotes.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object CallStatus {
    const val DISCOVERED = "DISCOVERED"
    const val WAITING_FOR_STABILITY = "WAITING_FOR_STABILITY"
    const val FILTERED_SHORT = "FILTERED_SHORT"
    const val TRANSCRIBING = "TRANSCRIBING"
    const val CLASSIFYING = "CLASSIFYING"
    const val COMPLETED = "COMPLETED"
    const val DISCARDED = "DISCARDED"
    const val FAILED = "FAILED"
}

@Entity(
    tableName = "call_records",
    indices = [
        Index(value = ["sourceUri"], unique = true),
        Index(value = ["contentHash"])
    ]
)
data class CallRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceUri: String,
    val fileName: String,
    val fileSize: Long,
    val modifiedAt: Long,
    val recordedAt: Long,
    val contentHash: String? = null,
    val durationMs: Long? = null,
    val phoneNumber: String? = null,
    val status: String = CallStatus.DISCOVERED,
    val transcript: String? = null,
    val errorMessage: String? = null,
    val processedAt: Long? = null
)
