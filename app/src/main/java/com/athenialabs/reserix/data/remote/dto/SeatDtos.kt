package com.athenialabs.reserix.data.remote.dto

import com.google.gson.annotations.SerializedName

data class SeatDto(
    val id: Long? = null,
    val seatId: Long? = null,
    val roomId: Long? = null,
    @SerializedName(value = "row", alternate = ["rowLabel", "seatRow"])
    val row: String? = null,
    @SerializedName(value = "column", alternate = ["col", "seatColumn"])
    val column: Int? = null,
    @SerializedName(value = "number", alternate = ["seatNumber", "no"])
    val number: Int? = null,
    @SerializedName(value = "label", alternate = ["seatLabel", "name"])
    val label: String? = null,
    @SerializedName(value = "type", alternate = ["seatType", "category"])
    val type: String? = null,
    val price: Int? = null,
    val status: String? = null
)
