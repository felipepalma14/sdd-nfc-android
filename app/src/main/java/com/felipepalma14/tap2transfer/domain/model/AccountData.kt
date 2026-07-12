package com.felipepalma14.tap2transfer.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class AccountData(
    val agency: String,
    val account: String,
    val holderName: String
)
