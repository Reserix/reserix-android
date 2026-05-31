package com.athenialabs.reserix.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CreatePaymentIntentRequestDto(
    val reservationId: Long
)

data class ConfirmPaymentRequestDto(
    val paymentId: Long,
    val result: String
)

data class PaymentIntentDto(
    val id: Long? = null,
    val paymentId: Long? = null,
    val reservationId: Long? = null,
    @SerializedName(value = "clientSecret", alternate = ["mockClientSecret", "reference", "paymentReference"])
    val clientSecret: String? = null,
    val amount: Int? = null,
    val currency: String? = null,
    val status: String? = null,
    val createdAt: String? = null
)
