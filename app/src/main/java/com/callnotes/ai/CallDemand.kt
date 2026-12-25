package com.callnotes.ai

data class CallDemand(
    val scheduled: Boolean,
    val discarded: Boolean,
    val customerName: String?,
    val phoneNumber: String?,
    val serviceDate: String?,
    val serviceTime: String?,
    val demand: String?,
    val summary: String?,
    val discardReason: String?
)
