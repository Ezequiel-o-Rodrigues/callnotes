package com.callnotes.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "demands",
    foreignKeys = [
        ForeignKey(
            entity = CallRecordEntity::class,
            parentColumns = ["id"],
            childColumns = ["callRecordId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["callRecordId"], unique = true)]
)
data class DemandEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val callRecordId: Long,
    val scheduled: Boolean,
    val discarded: Boolean,
    val customerName: String?,
    val phoneNumber: String?,
    val serviceDate: String?,
    val serviceTime: String?,
    val demand: String?,
    val summary: String?,
    val discardReason: String?,
    val createdAt: Long
)
