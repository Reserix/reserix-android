package com.athenialabs.reserix.data.mock

import com.athenialabs.reserix.domain.model.Movie
import com.athenialabs.reserix.domain.model.Reservation
import com.athenialabs.reserix.domain.model.ReservationStatus
import com.athenialabs.reserix.domain.model.Screening
import com.athenialabs.reserix.domain.model.Seat
import com.athenialabs.reserix.domain.model.SeatStatus
import com.athenialabs.reserix.domain.model.SeatType

object MockData {

    val movies = listOf(
        Movie(
            id = 1,
            title = "Stellar Collapse",
            description = "When a deep-space mining team discovers an alien artifact capable of collapsing stars, they race across the galaxy to prevent a cascade that could destroy civilization.",
            genre = "Sci-Fi",
            durationMinutes = 142,
            rating = 8.4,
            posterUrl = "https://images.unsplash.com/photo-1534809132-cf39df8302c6?w=400&h=600&fit=crop&auto=format",
            releaseYear = 2026,
            ageRating = "PG-13",
            language = "English",
            director = "Mira Vale"
        ),
        Movie(
            id = 2,
            title = "Neon Requiem",
            description = "A burnt-out detective in a rain-soaked megacity uncovers a conspiracy while hunting a killer who operates with impossible precision.",
            genre = "Noir",
            durationMinutes = 118,
            rating = 7.9,
            posterUrl = "https://images.unsplash.com/photo-1478720568477-152d9b5af96b?w=400&h=600&fit=crop&auto=format",
            releaseYear = 2025,
            ageRating = "R",
            language = "English",
            director = "Jonas Creed"
        ),
        Movie(
            id = 3,
            title = "The Last Migration",
            description = "Three generations displaced by rising seas. A sweeping epic on love, loss, and the human capacity for hope in an era of planetary crisis.",
            genre = "Drama",
            durationMinutes = 156,
            rating = 9.1,
            posterUrl = "https://images.unsplash.com/photo-1506905257736-3b9b84f8530e?w=400&h=600&fit=crop&auto=format",
            releaseYear = 2026,
            ageRating = "PG",
            language = "English",
            director = "Ari Noh"
        ),
        Movie(
            id = 4,
            title = "Velocity Protocol",
            description = "A covert extraction specialist hired to retrieve stolen bioweapon schematics from a fortified island — nothing about the mission is what it seems.",
            genre = "Action",
            durationMinutes = 109,
            rating = 7.6,
            posterUrl = "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=400&h=600&fit=crop&auto=format",
            releaseYear = 2025,
            ageRating = "PG-13",
            language = "English",
            director = "Dane Cross"
        ),
        Movie(
            id = 5,
            title = "Quiet Hours",
            description = "Two strangers keeping devastating secrets fall into a love that threatens to unravel everything they've built their lives on.",
            genre = "Romance",
            durationMinutes = 127,
            rating = 8.7,
            posterUrl = "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=400&h=600&fit=crop&auto=format",
            releaseYear = 2026,
            ageRating = "PG-13",
            language = "English",
            director = "Elena Frost"
        ),
        Movie(
            id = 6,
            title = "The Meridian Protocol",
            description = "A cryptographer receives an impossible message from herself 30 years in the future — containing the only way to prevent civilizational collapse.",
            genre = "Thriller",
            durationMinutes = 134,
            rating = 8.2,
            posterUrl = "https://images.unsplash.com/photo-1485846234645-a62644f84728?w=400&h=600&fit=crop&auto=format",
            releaseYear = 2026,
            ageRating = "PG-13",
            language = "English",
            director = "Nolan Pierce"
        )
    )

    val screenings = listOf(
        Screening(
            id = 1,
            movieId = 1,
            theaterName = "Apex Cineplex",
            roomName = "Hall A · IMAX",
            startTime = "Sat, Jul 12 · 7:30 PM",
            availableSeats = 47,
            minPrice = 12
        ),
        Screening(
            id = 2,
            movieId = 1,
            theaterName = "Apex Cineplex",
            roomName = "Hall B · Laser",
            startTime = "Sat, Jul 12 · 10:00 PM",
            availableSeats = 88,
            minPrice = 10
        ),
        Screening(
            id = 3,
            movieId = 2,
            theaterName = "Metro Cinema",
            roomName = "Screen 1 · Dolby",
            startTime = "Sun, Jul 13 · 8:00 PM",
            availableSeats = 23,
            minPrice = 11
        ),
        Screening(
            id = 4,
            movieId = 3,
            theaterName = "Vista Grand",
            roomName = "Premium Suite",
            startTime = "Mon, Jul 14 · 6:45 PM",
            availableSeats = 61,
            minPrice = 13
        ),
        Screening(
            id = 5,
            movieId = 4,
            theaterName = "Apex Cineplex",
            roomName = "Hall C · 4DX",
            startTime = "Tue, Jul 15 · 9:10 PM",
            availableSeats = 35,
            minPrice = 11
        ),
        Screening(
            id = 6,
            movieId = 5,
            theaterName = "Vista Grand",
            roomName = "Premium Suite",
            startTime = "Wed, Jul 16 · 6:00 PM",
            availableSeats = 52,
            minPrice = 14
        ),
        Screening(
            id = 7,
            movieId = 6,
            theaterName = "Metro Cinema",
            roomName = "Screen 2 · Atmos",
            startTime = "Thu, Jul 17 · 8:20 PM",
            availableSeats = 44,
            minPrice = 12
        ),
        Screening(
            id = 8,
            movieId = 3,
            theaterName = "Apex Cineplex",
            roomName = "Hall A · IMAX",
            startTime = "Fri, Jul 18 · 7:15 PM",
            availableSeats = 29,
            minPrice = 13
        ),
        Screening(
            id = 9,
            movieId = 4,
            theaterName = "Metro Cinema",
            roomName = "Screen 3",
            startTime = "Sat, Jul 19 · 5:40 PM",
            availableSeats = 72,
            minPrice = 10
        )
    )

    val seats = buildList {
        val rows = listOf("A", "B", "C", "D", "E", "F", "G", "H")

        rows.forEachIndexed { rowIndex, row ->
            for (number in 1..10) {
                add(
                    Seat(
                        id = rowIndex * 10L + number,
                        row = row,
                        number = number,
                        type = when (row) {
                            "E", "F" -> SeatType.PREMIUM
                            "G" -> SeatType.VIP
                            else -> SeatType.STANDARD
                        },
                        status = when {
                            row == "A" && number in 1..2 -> SeatStatus.CONFIRMED
                            row == "B" && number in 4..5 -> SeatStatus.CONFIRMED
                            row == "C" && number in 7..8 -> SeatStatus.PENDING
                            row == "D" && number in 3..5 -> SeatStatus.CONFIRMED
                            row == "E" && number in 9..10 -> SeatStatus.PENDING
                            row == "H" && number == 10 -> SeatStatus.DISABLED
                            else -> SeatStatus.AVAILABLE
                        }
                    )
                )
            }
        }
    }

    val reservations = listOf(
        Reservation(
            id = 1001,
            movieTitle = "Stellar Collapse",
            theaterName = "Apex Cineplex",
            roomName = "Hall A · IMAX",
            startTime = "Sat, Jul 12 · 7:30 PM",
            seats = listOf("E5", "E6"),
            totalPrice = 32,
            status = ReservationStatus.CONFIRMED
        ),
        Reservation(
            id = 1002,
            movieTitle = "The Last Migration",
            theaterName = "Metro Cinema",
            roomName = "Screen 2 · Atmos",
            startTime = "Tue, Jul 8 · 7:00 PM",
            seats = listOf("G7", "G8"),
            totalPrice = 28,
            status = ReservationStatus.PENDING
        ),
        Reservation(
            id = 1003,
            movieTitle = "Neon Requiem",
            theaterName = "Metro Cinema",
            roomName = "Screen 1 · Dolby",
            startTime = "Sun, Jul 13 · 8:00 PM",
            seats = listOf("D4"),
            totalPrice = 11,
            status = ReservationStatus.CONFIRMED
        ),
        Reservation(
            id = 1004,
            movieTitle = "Velocity Protocol",
            theaterName = "Apex Cineplex",
            roomName = "Hall C · 4DX",
            startTime = "Tue, Jul 15 · 9:10 PM",
            seats = listOf("C8", "C9"),
            totalPrice = 22,
            status = ReservationStatus.FAILED
        ),
        Reservation(
            id = 1005,
            movieTitle = "Quiet Hours",
            theaterName = "Vista Grand",
            roomName = "Premium Suite",
            startTime = "Wed, Jul 16 · 6:00 PM",
            seats = listOf("F3", "F4"),
            totalPrice = 34,
            status = ReservationStatus.CANCELED
        )
    )
}
