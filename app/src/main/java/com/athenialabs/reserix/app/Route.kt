package com.athenialabs.reserix.app

import android.net.Uri

sealed class Route(
    val route: String,
    val label: String
) {
    data object Home : Route("home", "Home")

    data object Movies : Route("movies", "Movies")

    data object Reservations : Route("reservations", "Tickets")

    data object Profile : Route("profile", "Profile")

    data object MovieDetail : Route("movie_detail/{movieId}", "Movie Detail") {
        fun create(movieId: Long): String = "movie_detail/$movieId"
    }

    data object SeatSelection : Route("seat_selection/{screeningId}", "Seats") {
        fun create(screeningId: Long): String = "seat_selection/$screeningId"
    }

    data object ReservationPending : Route(
        "reservation_pending/{screeningId}/{movieTitle}/{theaterName}/{roomName}/{startTime}/{seatLabels}/{totalPrice}",
        "Pending"
    ) {
        fun create(
            screeningId: Long,
            movieTitle: String,
            theaterName: String,
            roomName: String,
            startTime: String,
            seatLabels: String,
            totalPrice: Int
        ): String {
            return "reservation_pending/" +
                    "$screeningId/" +
                    "${Uri.encode(movieTitle)}/" +
                    "${Uri.encode(theaterName)}/" +
                    "${Uri.encode(roomName)}/" +
                    "${Uri.encode(startTime)}/" +
                    "${Uri.encode(seatLabels)}/" +
                    totalPrice
        }
    }

    data object Payment : Route(
        "payment/{screeningId}/{movieTitle}/{theaterName}/{roomName}/{startTime}/{seatLabels}/{totalPrice}",
        "Payment"
    ) {
        fun create(
            screeningId: Long,
            movieTitle: String,
            theaterName: String,
            roomName: String,
            startTime: String,
            seatLabels: String,
            totalPrice: Int
        ): String {
            return "payment/" +
                    "$screeningId/" +
                    "${Uri.encode(movieTitle)}/" +
                    "${Uri.encode(theaterName)}/" +
                    "${Uri.encode(roomName)}/" +
                    "${Uri.encode(startTime)}/" +
                    "${Uri.encode(seatLabels)}/" +
                    totalPrice
        }
    }

    data object PaymentSuccess : Route(
        "payment_success/{movieTitle}/{theaterName}/{roomName}/{startTime}/{seatLabels}/{totalPrice}",
        "Success"
    ) {
        fun create(
            movieTitle: String,
            theaterName: String,
            roomName: String,
            startTime: String,
            seatLabels: String,
            totalPrice: Int
        ): String {
            return "payment_success/" +
                    "${Uri.encode(movieTitle)}/" +
                    "${Uri.encode(theaterName)}/" +
                    "${Uri.encode(roomName)}/" +
                    "${Uri.encode(startTime)}/" +
                    "${Uri.encode(seatLabels)}/" +
                    totalPrice
        }
    }

    data object PaymentFailed : Route(
        "payment_failed/{screeningId}/{movieTitle}/{theaterName}/{roomName}/{startTime}/{seatLabels}/{totalPrice}",
        "Failed"
    ) {
        fun create(
            screeningId: Long,
            movieTitle: String,
            theaterName: String,
            roomName: String,
            startTime: String,
            seatLabels: String,
            totalPrice: Int
        ): String {
            return "payment_failed/" +
                    "$screeningId/" +
                    "${Uri.encode(movieTitle)}/" +
                    "${Uri.encode(theaterName)}/" +
                    "${Uri.encode(roomName)}/" +
                    "${Uri.encode(startTime)}/" +
                    "${Uri.encode(seatLabels)}/" +
                    totalPrice
        }
    }

    data object Ticket : Route(
        "ticket/{movieTitle}/{theaterName}/{roomName}/{startTime}/{seatLabels}/{totalPrice}",
        "Ticket"
    ) {
        fun create(
            movieTitle: String,
            theaterName: String,
            roomName: String,
            startTime: String,
            seatLabels: String,
            totalPrice: Int
        ): String {
            return "ticket/" +
                    "${Uri.encode(movieTitle)}/" +
                    "${Uri.encode(theaterName)}/" +
                    "${Uri.encode(roomName)}/" +
                    "${Uri.encode(startTime)}/" +
                    "${Uri.encode(seatLabels)}/" +
                    totalPrice
        }
    }

    data object Login : Route("login", "Login")

    data object Register : Route("register", "Register")

    data object Splash : Route("splash", "Splash")
}
