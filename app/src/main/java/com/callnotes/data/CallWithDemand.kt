package com.callnotes.data

import androidx.room.Embedded
import androidx.room.Relation

data class CallWithDemand(
    @Embedded val call: CallRecordEntity,
    @Relation(parentColumn = "id", entityColumn = "callRecordId")
    val demand: DemandEntity?
)
