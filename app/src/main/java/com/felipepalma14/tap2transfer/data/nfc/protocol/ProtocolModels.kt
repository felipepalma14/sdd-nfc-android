package com.felipepalma14.tap2transfer.data.nfc.protocol

import kotlinx.serialization.Serializable

@Serializable
data class StatusRequest(
    val sessionId: String
)

@Serializable
data class StatusResponse(
    val status: String,
    val agency: String? = null,
    val account: String? = null,
    val holderName: String? = null
)

@Serializable
data class SessionAck(
    val sessionId: String,
    val status: String
)

@Serializable
data class EndSessionRequest(
    val sessionId: String,
    val status: String
)

@Serializable
data class AckResponse(
    val status: String
)

@Serializable
data class ErrorResponse(
    val message: String
)
