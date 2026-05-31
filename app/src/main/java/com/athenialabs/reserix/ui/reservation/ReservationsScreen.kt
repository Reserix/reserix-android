package com.athenialabs.reserix.ui.reservation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EventSeat
import androidx.compose.material.icons.rounded.LocalMovies
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.athenialabs.reserix.core.design.EmptyView
import com.athenialabs.reserix.core.design.ErrorView
import com.athenialabs.reserix.core.design.LoadingView
import com.athenialabs.reserix.domain.model.Reservation
import com.athenialabs.reserix.domain.model.ReservationStatus

@Composable
fun ReservationsScreen(
    reservations: List<Reservation>,
    isLoading: Boolean = false,
    isRefreshing: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    onBrowseMovies: () -> Unit,
    onViewTicket: (Reservation) -> Unit
) {
    var selectedFilter by rememberSaveable { mutableStateOf(ReservationFilter.ALL) }

    val shownReservations = reservations.filter { reservation ->
        selectedFilter.status == null || reservation.status == selectedFilter.status
    }

    if (reservations.isEmpty() && isLoading) {
        ReservationsStateShell {
            LoadingView(message = "Loading tickets...")
        }
        return
    }

    if (reservations.isEmpty() && errorMessage != null) {
        ReservationsStateShell {
            ErrorView(
                message = errorMessage,
                onRetry = onRetry
            )
        }
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07090F))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0x331086C7),
                        Color.Transparent
                    ),
                    radius = 950f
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
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            item {
                ReservationsHeader(
                    reservations = reservations,
                    onBrowseMovies = onBrowseMovies
                )
            }

            if (isRefreshing) {
                item {
                    RefreshingReservationsNotice()
                }
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(ReservationFilter.values().toList()) { filter ->
                        ReservationFilterChip(
                            filter = filter,
                            selected = selectedFilter == filter,
                            count = filter.count(reservations),
                            onClick = { selectedFilter = filter }
                        )
                    }
                }
            }

            if (shownReservations.isEmpty()) {
                item {
                    EmptyView(
                        title = "No ${selectedFilter.label.lowercase()} reservations",
                        message = "Switch filter or book a new movie."
                    )
                }
            } else {
                items(
                    items = shownReservations,
                    key = { it.id }
                ) { reservation ->
                    ReservationCard(
                        reservation = reservation,
                        onBrowseMovies = onBrowseMovies,
                        onViewTicket = {
                            onViewTicket(reservation)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReservationsStateShell(
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07090F))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun RefreshingReservationsNotice() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF111827),
        border = BorderStroke(1.dp, Color(0x3333E6FF))
    ) {
        Text(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
            text = "Updating tickets...",
            color = Color(0xFF8C9BB5),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ReservationsHeader(
    reservations: List<Reservation>,
    onBrowseMovies: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "My Reservations",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Manage active bookings, tickets, and failed payments.",
                    color = Color(0xFF8C9BB5),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0x2200D4FF))
                    .border(1.dp, Color(0x5533E6FF), RoundedCornerShape(18.dp))
                    .clickable(onClick = onBrowseMovies)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalMovies,
                    contentDescription = "Browse movies",
                    tint = Color(0xFF00D4FF),
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ReservationMiniStat(
                modifier = Modifier.weight(1f),
                label = "Total",
                value = reservations.size.toString(),
                color = Color(0xFF00D4FF)
            )
            ReservationMiniStat(
                modifier = Modifier.weight(1f),
                label = "Confirmed",
                value = reservations.count { it.status == ReservationStatus.CONFIRMED }.toString(),
                color = Color(0xFF34D399)
            )
            ReservationMiniStat(
                modifier = Modifier.weight(1f),
                label = "Pending",
                value = reservations.count { it.status == ReservationStatus.PENDING }.toString(),
                color = Color(0xFFF59E0B)
            )
        }
    }
}

@Composable
private fun ReservationMiniStat(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    color: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF0D1120),
        border = BorderStroke(1.dp, Color(0xFF263247))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 13.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                color = color,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black
            )
            Text(
                text = label,
                color = Color(0xFF8C9BB5),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ReservationFilterChip(
    filter: ReservationFilter,
    selected: Boolean,
    count: Int,
    onClick: () -> Unit
) {
    val color = filter.color

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) color.copy(alpha = 0.16f) else Color(0xFF111827))
            .border(
                width = 1.dp,
                color = if (selected) color.copy(alpha = 0.48f) else Color(0xFF263247),
                shape = RoundedCornerShape(999.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = filter.label,
            color = if (selected) color else Color(0xFF8C9BB5),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold
        )

        Box(
            modifier = Modifier
                .size(19.dp)
                .clip(CircleShape)
                .background(if (selected) color.copy(alpha = 0.18f) else Color(0xFF1A1F30)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = count.toString(),
                color = if (selected) color else Color(0xFF64748B),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
private fun ReservationCard(
    reservation: Reservation,
    onBrowseMovies: () -> Unit,
    onViewTicket: () -> Unit
) {
    val statusColor = reservation.statusColor()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        statusColor.copy(alpha = 0.46f),
                        Color(0x22263247)
                    )
                ),
                shape = RoundedCornerShape(28.dp)
            ),
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFF0D1120),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusPill(
                        text = reservation.status.label,
                        color = statusColor
                    )

                    Text(
                        text = reservation.movieTitle,
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = "Reservation #${reservation.id}",
                        color = Color(0xFF64748B),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(statusColor.copy(alpha = 0.14f))
                        .border(
                            width = 1.dp,
                            color = statusColor.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (reservation.status) {
                            ReservationStatus.CONFIRMED -> Icons.Rounded.CheckCircle
                            ReservationStatus.PENDING -> Icons.Rounded.Timer
                            else -> Icons.Rounded.ReceiptLong
                        },
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF090D18))
                    .border(
                        width = 1.dp,
                        color = Color(0xFF263247),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ReservationInfo(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.Place,
                        label = "Theater",
                        value = reservation.theaterName
                    )

                    ReservationInfo(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.LocalMovies,
                        label = "Room",
                        value = reservation.roomName
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ReservationInfo(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.Schedule,
                        label = "Date & Time",
                        value = reservation.startTime
                    )

                    ReservationInfo(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.EventSeat,
                        label = "Seats",
                        value = reservation.seats.joinToString(", ")
                    )
                }
            }

            if (reservation.status == ReservationStatus.PENDING) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x22F59E0B))
                        .border(1.dp, Color(0x55F59E0B), RoundedCornerShape(16.dp))
                        .padding(horizontal = 13.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Payment pending · seats held for a limited time",
                        color = Color(0xFFF59E0B),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = "Total",
                        color = Color(0xFF64748B),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "$${reservation.totalPrice}",
                        color = Color(0xFF00D4FF),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black
                    )
                }

                when (reservation.status) {
                    ReservationStatus.CONFIRMED -> {
                        Button(
                            modifier = Modifier.height(42.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF34D399),
                                contentColor = Color(0xFF04140D)
                            ),
                            contentPadding = PaddingValues(horizontal = 15.dp),
                            onClick = onViewTicket
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ReceiptLong,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = "View Ticket",
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    ReservationStatus.PENDING -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0x1AF59E0B),
                            border = BorderStroke(1.dp, Color(0x44F59E0B))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Payments,
                                    contentDescription = null,
                                    tint = Color(0xFFF59E0B),
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = "Awaiting payment",
                                    color = Color(0xFFF59E0B),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }

                    ReservationStatus.FAILED,
                    ReservationStatus.EXPIRED,
                    ReservationStatus.CANCELED -> {
                        OutlinedButton(
                            modifier = Modifier.height(42.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0x5533E6FF)),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            onClick = onBrowseMovies
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalMovies,
                                contentDescription = null,
                                tint = Color(0xFF00D4FF),
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = "Book Again",
                                color = Color(0xFF00D4FF),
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
private fun ReservationInfo(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    value: String
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF64748B),
                modifier = Modifier.size(15.dp)
            )

            Text(
                text = label,
                color = Color(0xFF64748B),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }

        Text(
            text = value,
            color = Color.White,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 2
        )
    }
}

@Composable
private fun StatusPill(
    text: String,
    color: Color
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

private enum class ReservationFilter(
    val label: String,
    val status: ReservationStatus?,
    val color: Color
) {
    ALL("All", null, Color(0xFF00D4FF)),
    PENDING("Pending", ReservationStatus.PENDING, Color(0xFFF59E0B)),
    CONFIRMED("Confirmed", ReservationStatus.CONFIRMED, Color(0xFF34D399)),
    CANCELED("Canceled", ReservationStatus.CANCELED, Color(0xFF94A3B8)),
    EXPIRED("Expired", ReservationStatus.EXPIRED, Color(0xFF94A3B8)),
    FAILED("Failed", ReservationStatus.FAILED, Color(0xFFEF4444));

    fun count(reservations: List<Reservation>): Int {
        return if (status == null) {
            reservations.size
        } else {
            reservations.count { it.status == status }
        }
    }
}

private val ReservationStatus.label: String
    get() = when (this) {
        ReservationStatus.PENDING -> "PENDING"
        ReservationStatus.CONFIRMED -> "CONFIRMED"
        ReservationStatus.CANCELED -> "CANCELED"
        ReservationStatus.EXPIRED -> "EXPIRED"
        ReservationStatus.FAILED -> "FAILED"
    }

private fun ReservationStatus.statusColor(): Color {
    return when (this) {
        ReservationStatus.CONFIRMED -> Color(0xFF34D399)
        ReservationStatus.PENDING -> Color(0xFFF59E0B)
        ReservationStatus.CANCELED -> Color(0xFF94A3B8)
        ReservationStatus.EXPIRED -> Color(0xFF94A3B8)
        ReservationStatus.FAILED -> Color(0xFFEF4444)
    }
}

private fun Reservation.statusColor(): Color {
    return status.statusColor()
}
