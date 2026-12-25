package com.callnotes.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface CallDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCall(call: CallRecordEntity): Long

    @Query("SELECT * FROM call_records WHERE sourceUri = :sourceUri LIMIT 1")
    suspend fun findCallBySource(sourceUri: String): CallRecordEntity?

    @Query(
        """
        SELECT * FROM call_records
        WHERE contentHash = :contentHash AND status IN ('COMPLETED', 'DISCARDED')
        LIMIT 1
        """
    )
    suspend fun findCompletedByHash(contentHash: String): CallRecordEntity?

    @Query(
        """
        UPDATE call_records SET
            fileName = :fileName,
            fileSize = :fileSize,
            modifiedAt = :modifiedAt,
            recordedAt = :recordedAt,
            phoneNumber = :phoneNumber
        WHERE id = :id
        """
    )
    suspend fun updateFileMetadata(
        id: Long,
        fileName: String,
        fileSize: Long,
        modifiedAt: Long,
        recordedAt: Long,
        phoneNumber: String?
    )

    @Query(
        """
        UPDATE call_records SET
            status = :status,
            durationMs = :durationMs,
            transcript = :transcript,
            errorMessage = :errorMessage,
            processedAt = :processedAt
        WHERE id = :id
        """
    )
    suspend fun updateProcessing(
        id: Long,
        status: String,
        durationMs: Long? = null,
        transcript: String? = null,
        errorMessage: String? = null,
        processedAt: Long? = null
    )

    @Query(
        """
        UPDATE call_records SET
            status = :status,
            errorMessage = :errorMessage,
            processedAt = :processedAt
        WHERE id = :id
        """
    )
    suspend fun markFailed(id: Long, status: String, errorMessage: String, processedAt: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDemand(demand: DemandEntity)

    @Query("DELETE FROM demands WHERE callRecordId = :callRecordId")
    suspend fun deleteDemandForCall(callRecordId: Long)

    @Query("UPDATE call_records SET contentHash = :contentHash WHERE id = :id")
    suspend fun updateContentHash(id: Long, contentHash: String)

    @Query("UPDATE call_records SET phoneNumber = :phoneNumber WHERE id = :id")
    suspend fun updatePhoneNumber(id: Long, phoneNumber: String?)

    @Query("UPDATE demands SET phoneNumber = :phoneNumber WHERE callRecordId = :callRecordId")
    suspend fun updateDemandPhoneNumber(callRecordId: Long, phoneNumber: String?)

    @Transaction
    @Query("SELECT * FROM call_records ORDER BY recordedAt DESC")
    suspend fun getCallsWithDemands(): List<CallWithDemand>

    @Transaction
    @Query("SELECT * FROM call_records ORDER BY recordedAt DESC")
    fun observeCallsWithDemands(): Flow<List<CallWithDemand>>

    @Transaction
    @Query("SELECT * FROM call_records WHERE id = :id LIMIT 1")
    suspend fun getCallWithDemand(id: Long): CallWithDemand?
}
