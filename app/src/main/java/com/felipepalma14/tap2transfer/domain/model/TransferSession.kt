package com.felipepalma14.tap2transfer.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class TransferSession(
    val sessionId: String,
    val amount: Double,
    val currency: String = "BRL",
    val timestamp: Long = System.currentTimeMillis()
)
