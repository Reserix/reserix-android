package com.athenialabs.reserix.ui.reservation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.EventSeat
import androidx.compose.material.icons.rounded.LocalMovies
import androidx.compose.material.icons.rounded.LockClock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private const val SeatLockSeconds = 5 * 60

@Composable
fun ReservationPendingScreen(
    movieTitle: String,
    theaterName: String,
    roomName: String,
    startTime: String,
    seatLabels: String,
    totalPrice: Int,
    onExpired: () -> Unit,
    onCancel: () -> Unit,
    onChooseSeatsAgain: () -> Unit,
    onPayClick: () -> Unit
) {
    var remainingSeconds by remember { mutableIntStateOf(SeatLockSeconds) }

    LaunchedEffect(Unit) {
        while (remainingSeconds > 0) {
            delay(1000)
            remainingSeconds -= 1
        }
    }

    LaunchedEffect(remainingSeconds) {
        if (remainingSeconds == 0) {
            onExpired()
        }
    }

    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val expired = remainingSeconds <= 0
    val progress = (remainingSeconds.toFloat() / SeatLockSeconds.toFloat()).coerceIn(0f, 1f)
    val accent = if (expired) Color(0xFFEF4444) else Color(0xFF00D4FF)

    BackHandler(enabled = !expired) {
        onCancel()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07090F))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        if (expired) Color(0x22EF4444) else Color(0x332054FF),
                        Color.Transparent
                    ),
                    radius = 920f
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 18.dp,
                end = 16.dp,
                bottom = 30.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(
                        text = if (expired) "Seat Lock Expired" else "Reservation Pending",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = if (expired) {
                            "The selected seats were released. Pick seats again to continue."
                        } else {
                            "Your seats are locked for a short time. Complete payment to confirm the ticket."
                        },
                        color = Color(0xFF8C9BB5),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    accent.copy(alpha = 0.42f),
                                    Color(0x22263247)
                                )
                            ),
                            shape = RoundedCornerShape(32.dp)
                        ),
                    shape = RoundedCornerShape(32.dp),
                    color = Color(0xFF0D1120)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        LockCountdownPanel(
                            minutes = minutes,
                            seconds = seconds,
                            progress = progress,
                            expired = expired,
                            accent = accent
                        )

                        StatusNotice(
                            expired = expired,
                            accent = accent
                        )

                        ReservationSummaryCard(
                            movieTitle = movieTitle,
                            theaterName = theaterName,
                            roomName = roomName,
                            startTime = startTime,
                            seatLabels = seatLabels,
                            totalPrice = totalPrice
                        )

                        Button(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(18.dp),
                            enabled = true,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (expired) Color(0xFF00D4FF) else Color(0xFF00D4FF),
                                contentColor = Color(0xFF071018),
                                disabledContainerColor = Color(0xFF243044),
                                disabledContentColor = Color(0xFF64748B)
                            ),
                            onClick = {
                                if (expired) {
                                    onChooseSeatsAgain()
                                } else {
                                    onPayClick()
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (expired) Icons.Rounded.EventSeat else Icons.Rounded.Payments,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (expired) "Choose Seats Again" else "Pay Now",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        OutlinedButton(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, if (expired) Color(0x33475569) else Color(0x5533E6FF)),
                            enabled = !expired,
                            onClick = onCancel
                        ) {
                            Text(
                                text = "Cancel Reservation",
                                color = if (expired) Color(0xFF64748B) else Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LockCountdownPanel(
    minutes: Int,
    seconds: Int,
    progress: Float,
    expired: Boolean,
    accent: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.horizontalGradient(
                    colors = if (expired) {
                        listOf(Color(0x22EF4444), Color(0x1107090F))
                    } else {
                        listOf(Color(0x332054FF), Color(0x3300D4FF))
                    }
                )
            )
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(26.dp))
            .padding(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.12f))
                    .border(1.dp, accent.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LockClock,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(26.dp)
                )
            }

            Text(
                text = "%02d:%02d".format(minutes, seconds),
                color = accent,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Black
            )

            Text(
                text = if (expired) "LOCK EXPIRED" else "SEAT LOCK ACTIVE",
                color = accent,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold
            )

            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = accent,
                trackColor = Color(0xFF20283A)
            )
        }
    }
}

@Composable
private fun StatusNotice(
    expired: Boolean,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = accent.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.AccessTime,
                contentDescription = null,
                tint = accent
            )

            Text(
                text = if (expired) {
                    "The lock is gone. Those seats can now be selected by someone else."
                } else {
                    "Do not leave this step too long. Locked seats are not final tickets yet."
                },
                color = if (expired) Color(0xFFFCA5A5) else Color(0xFF9AA6BA),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ReservationSummaryCard(
    movieTitle: String,
    theaterName: String,
    roomName: String,
    startTime: String,
    seatLabels: String,
    totalPrice: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF090D18))
            .border(1.dp, Color(0xFF263247), RoundedCornerShape(22.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        PendingInfoLine(Icons.Rounded.LocalMovies, "Movie", movieTitle)
        PendingInfoLine(Icons.Rounded.Place, "Cinema", "$theaterName · $roomName")
        PendingInfoLine(Icons.Rounded.Schedule, "Time", startTime)
        PendingInfoLine(Icons.Rounded.EventSeat, "Seats", seatLabels.replace(",", ", "))
        PendingInfoLine(Icons.Rounded.Payments, "Total", "$$totalPrice", highlight = true)
    }
}

@Composable
private fun PendingInfoLine(
    icon: ImageVector,
    label: String,
    value: String,
    highlight: Boolean = false
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (highlight) Color(0xFF00D4FF) else Color(0xFF8C9BB5),
            modifier = Modifier.size(20.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = label,
                color = Color(0xFF8C9BB5),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = value,
                color = if (highlight) Color(0xFF00D4FF) else Color.White,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
