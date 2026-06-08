package com.athenialabs.reserix.domain.model

fun SeatType.price(): Int {
    return when (this) {
        SeatType.STANDARD -> 12
        SeatType.PREMIUM -> 16
        SeatType.VIP -> 22
        SeatType.DISABLED -> 0
    }
}

fun Screening.priceFor(type: SeatType): Int {
    return seatPrices[type] ?: type.price()
}
