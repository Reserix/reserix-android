package com.athenialabs.reserix.ui.ticket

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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.EventSeat
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalMovies
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.abs

@Composable
fun TicketScreen(
    movieTitle: String,
    theaterName: String,
    roomName: String,
    startTime: String,
    seatLabels: String,
    totalPrice: Int,
    onBackReservations: () -> Unit,
    onBackHome: () -> Unit
) {
    val reservationCode = rememberTicketCode(
        movieTitle = movieTitle,
        seatLabels = seatLabels,
        totalPrice = totalPrice
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07090F))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0x2234D399),
                        Color.Transparent
                    ),
                    radius = 900f
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 18.dp,
                end = 16.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                TicketCard(
                    movieTitle = movieTitle,
                    theaterName = theaterName,
                    roomName = roomName,
                    startTime = startTime,
                    seatLabels = seatLabels,
                    totalPrice = totalPrice,
                    reservationCode = reservationCode
                )
            }

            item {
                TicketNotice()
            }

            item {
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(17.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00D4FF),
                        contentColor = Color(0xFF071018)
                    ),
                    onClick = onBackHome
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Back Home",
                        fontWeight = FontWeight.Black
                    )
                }
            }

            item {
                OutlinedButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(17.dp),
                    border = BorderStroke(1.dp, Color(0xFF263247)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color(0xFF111827),
                        contentColor = Color(0xFF8C9BB5)
                    ),
                    onClick = onBackReservations
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ConfirmationNumber,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Back to Reservations",
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun TicketCard(
    movieTitle: String,
    theaterName: String,
    roomName: String,
    startTime: String,
    seatLabels: String,
    totalPrice: Int,
    reservationCode: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x7734D399),
                        Color(0x22263247)
                    )
                ),
                shape = RoundedCornerShape(34.dp)
            ),
        shape = RoundedCornerShape(34.dp),
        color = Color(0xFF0D1120)
    ) {
        Column {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0x2210B981),
                                Color(0x0900D4FF),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalMovies,
                                contentDescription = null,
                                tint = Color(0xFF34D399),
                                modifier = Modifier.size(16.dp)
                            )

                            Text(
                                text = "CONFIRMED TICKET",
                                color = Color(0xFF34D399),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Text(
                            text = movieTitle,
                            color = Color.White,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black
                        )
                    }

                    StatusBadge()
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TicketHeaderInfo(
                        icon = Icons.Rounded.CalendarMonth,
                        text = startTime.substringBefore("·").trim().ifBlank { startTime }
                    )

                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF475569))
                    )

                    TicketHeaderInfo(
                        icon = Icons.Rounded.Schedule,
                        text = startTime.substringAfter("·", startTime).trim()
                    )
                }
            }

            PerforatedSeparator()

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TicketDetailItem(
                            modifier = Modifier.weight(1f),
                            label = "Theater",
                            value = theaterName
                        )
                        TicketDetailItem(
                            modifier = Modifier.weight(1f),
                            label = "Room",
                            value = roomName
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TicketDetailItem(
                            modifier = Modifier.weight(1f),
                            label = "Seats",
                            value = seatLabels.replace(",", ", ")
                        )
                        TicketDetailItem(
                            modifier = Modifier.weight(1f),
                            label = "Seat Type",
                            value = seatTypeLabel(seatLabels)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TicketDetailItem(
                            modifier = Modifier.weight(1f),
                            label = "Total Paid",
                            value = "$${totalPrice}",
                            highlight = true
                        )
                        TicketDetailItem(
                            modifier = Modifier.weight(1f),
                            label = "Reservation",
                            value = reservationCode
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color(0x2234D399))
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TicketQrCode(
                        seed = reservationCode.hashCode()
                    )

                    Text(
                        text = reservationCode,
                        color = Color(0xFF64748B),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
private fun TicketHeaderInfo(
    icon: ImageVector,
    text: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF34D399),
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = text,
            color = Color(0xFFC9D4E8),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun StatusBadge() {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = Color(0x2234D399),
        border = BorderStroke(1.dp, Color(0x5534D399))
    ) {
        Text(
            text = "CONFIRMED",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            color = Color(0xFF34D399),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
private fun PerforatedSeparator() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(Color(0xFF07090F))
                .border(1.dp, Color(0xFF263247), CircleShape)
        )

        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(28) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(Color(0x3334D399))
                )
            }
        }

        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(Color(0xFF07090F))
                .border(1.dp, Color(0xFF263247), CircleShape)
        )
    }
}

@Composable
private fun TicketDetailItem(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    highlight: Boolean = false
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label.uppercase(),
            color = Color(0xFF64748B),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )

        Text(
            text = value,
            color = if (highlight) Color(0xFF00D4FF) else Color.White,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Black,
            maxLines = 2
        )
    }
}

@Composable
private fun TicketQrCode(
    seed: Int
) {
    val filled = rememberQrPattern(seed)

    Box(
        modifier = Modifier
            .size(138.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .padding(13.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            repeat(7) { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    repeat(7) { col ->
                        val index = row * 7 + col
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (index in filled) {
                                        Color(0xFF0F172A)
                                    } else {
                                        Color.Transparent
                                    }
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TicketNotice() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color(0x2200D4FF),
        border = BorderStroke(1.dp, Color(0x5533E6FF))
    ) {
        Row(
            modifier = Modifier.padding(15.dp),
            horizontalArrangement = Arrangement.spacedBy(11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.ConfirmationNumber,
                contentDescription = null,
                tint = Color(0xFF00D4FF),
                modifier = Modifier.size(22.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Scan at cinema entrance",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Keep this ticket available until the movie starts.",
                    color = Color(0xFF8C9BB5),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private fun rememberTicketCode(
    movieTitle: String,
    seatLabels: String,
    totalPrice: Int
): String {
    val hash = abs("$movieTitle-$seatLabels-$totalPrice".hashCode()) % 9000 + 1000
    return "RES-$hash"
}

private fun rememberQrPattern(seed: Int): Set<Int> {
    val fixed = setOf(
        0, 1, 2, 7, 8, 9, 14, 15, 16,
        4, 5, 6, 11, 12, 13,
        32, 33, 34, 39, 40, 41, 46, 47, 48
    )

    val generated = (0 until 49).filter { index ->
        ((index * 31 + seed) % 5 == 0) || ((index + seed) % 7 == 0)
    }

    return fixed + generated
}

private fun seatTypeLabel(
    seatLabels: String
): String {
    val labels = seatLabels.split(",").map { it.trim() }
    return when {
        labels.any { it.startsWith("G") } -> "VIP"
        labels.any { it.startsWith("E") || it.startsWith("F") } -> "Premium"
        else -> "Standard"
    }
}
