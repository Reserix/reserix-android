package com.athenialabs.reserix.ui.seat

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.athenialabs.reserix.domain.model.Screening
import com.athenialabs.reserix.domain.model.Seat
import com.athenialabs.reserix.domain.model.SeatStatus
import com.athenialabs.reserix.domain.model.SeatType
import com.athenialabs.reserix.domain.model.priceFor
import com.athenialabs.reserix.ui.theme.AccentPurple
import com.athenialabs.reserix.ui.theme.BackgroundDark
import com.athenialabs.reserix.ui.theme.BorderDark
import com.athenialabs.reserix.ui.theme.BorderStrongDark
import com.athenialabs.reserix.ui.theme.PrimaryBlue
import com.athenialabs.reserix.ui.theme.PrimaryBlueDark
import com.athenialabs.reserix.ui.theme.SuccessGreen
import com.athenialabs.reserix.ui.theme.SurfaceDark
import com.athenialabs.reserix.ui.theme.SurfaceVariantDark
import com.athenialabs.reserix.ui.theme.TextMutedDark
import com.athenialabs.reserix.ui.theme.TextPrimaryDark
import com.athenialabs.reserix.ui.theme.TextSecondaryDark
import com.athenialabs.reserix.ui.theme.WarningOrange

@Composable
fun SeatSelectionScreen(
    screening: Screening,
    movieTitle: String,
    seats: List<Seat>,
    onReserveClick: (Long, String, Int) -> Unit
) {
    val selectedSeats = remember(screening.id) {
        mutableStateListOf<Long>()
    }

    val selectedSeatModels = seats
        .filter { selectedSeats.contains(it.id) }
        .sortedWith(compareBy<Seat> { it.row }.thenBy { it.number })

    val selectedLabels = selectedSeatModels.joinToString(", ") {
        "${it.row}${it.number}"
    }

    val compactSelectedLabels = selectedSeatModels.joinToString(",") {
        "${it.row}${it.number}"
    }

    val totalPrice = selectedSeatModels.sumOf {
        screening.priceFor(it.type)
    }

    val availableCount = seats.count {
        it.status == SeatStatus.AVAILABLE
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        PrimaryBlue.copy(alpha = 0.14f),
                        AccentPurple.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    radius = 980f
                )
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = 12.dp,
                    end = 16.dp,
                    bottom = 18.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    MovieInfoBar(
                        movieTitle = movieTitle,
                        screening = screening,
                        availableCount = availableCount
                    )
                }

                item {
                    ScreenIndicator()
                }

                item {
                    SeatMapCard(
                        seats = seats,
                        selectedSeatIds = selectedSeats,
                        onSeatClick = { seat ->
                            if (seat.status != SeatStatus.AVAILABLE) {
                                return@SeatMapCard
                            }

                            if (selectedSeats.contains(seat.id)) {
                                selectedSeats.remove(seat.id)
                            } else {
                                if (selectedSeats.size >= 8) {
                                    return@SeatMapCard
                                }
                                selectedSeats.add(seat.id)
                            }
                        }
                    )
                }

                item {
                    SeatLegend()
                }

                item {
                    SeatRulesCard()
                }
            }

            ReservationSummary(
                selectedCount = selectedSeats.size,
                selectedLabels = selectedLabels,
                totalPrice = totalPrice,
                enabled = selectedSeats.isNotEmpty(),
                onReserveClick = {
                    onReserveClick(
                        screening.id,
                        compactSelectedLabels,
                        totalPrice
                    )
                }
            )
        }
    }
}

@Composable
private fun MovieInfoBar(
    movieTitle: String,
    screening: Screening,
    availableCount: Int
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, BorderDark)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    PrimaryBlue.copy(alpha = 0.22f),
                                    AccentPurple.copy(alpha = 0.18f)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = PrimaryBlue.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.EventSeat,
                        contentDescription = null,
                        tint = PrimaryBlue,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = movieTitle,
                        color = TextPrimaryDark,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "${screening.theaterName} · ${screening.roomName}",
                        color = TextSecondaryDark,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InfoPill(
                    label = screening.startTime,
                    modifier = Modifier.weight(1f)
                )

                InfoPill(
                    label = "$availableCount seats left",
                    highlighted = true
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Wifi,
                    contentDescription = null,
                    tint = SuccessGreen,
                    modifier = Modifier.size(14.dp)
                )

                Text(
                    text = "Seat status updates every 6 seconds",
                    color = SuccessGreen,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun InfoPill(
    label: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(
                if (highlighted) PrimaryBlue.copy(alpha = 0.13f) else SurfaceVariantDark
            )
            .border(
                width = 1.dp,
                color = if (highlighted) PrimaryBlue.copy(alpha = 0.32f) else BorderDark,
                shape = RoundedCornerShape(999.dp)
            )
            .padding(horizontal = 10.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (highlighted) PrimaryBlue else TextSecondaryDark,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ScreenIndicator() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            PrimaryBlue.copy(alpha = 0.62f),
                            Color.Transparent
                        )
                    )
                )
        )

        Box(
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(28.dp)
                .border(
                    width = 1.dp,
                    color = PrimaryBlue.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(
                        bottomStart = 90.dp,
                        bottomEnd = 90.dp
                    )
                )
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            PrimaryBlue.copy(alpha = 0.04f),
                            Color.Transparent
                        )
                    )
                )
        )

        Text(
            text = "SCREEN",
            color = TextMutedDark.copy(alpha = 0.72f),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
private fun SeatMapCard(
    seats: List<Seat>,
    selectedSeatIds: List<Long>,
    onSeatClick: (Seat) -> Unit
) {
    val rows = seats
        .groupBy { it.row }
        .toSortedMap(compareBy { rowLabel -> rowSortKey(rowLabel) })
    val horizontalScrollState = rememberScrollState()
    val maxSeatCount = rows.values.maxOfOrNull { it.size } ?: 0
    val denseLayout = maxSeatCount > 18
    val seatSize = if (denseLayout) 22.dp else 28.dp
    val seatGap = if (denseLayout) 3.dp else 5.dp
    val aisleGap = if (denseLayout) 12.dp else 14.dp
    val labelWidth = 26.dp
    val showSeatNumbers = !denseLayout || maxSeatCount <= 30

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = Color(0xCC0D1120),
        border = BorderStroke(1.dp, BorderDark)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (denseLayout) {
                Text(
                    text = "Swipe horizontally to view all ${maxSeatCount} seats in each row",
                    color = TextSecondaryDark,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(horizontalScrollState),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rows.forEach { (row, rowSeats) ->
                        SeatRow(
                            row = row,
                            rowSeats = rowSeats.sortedBy { it.number },
                            selectedSeatIds = selectedSeatIds,
                            labelWidth = labelWidth,
                            seatSize = seatSize,
                            seatGap = seatGap,
                            aisleGap = aisleGap,
                            showSeatNumbers = showSeatNumbers,
                            onSeatClick = onSeatClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SeatRow(
    row: String,
    rowSeats: List<Seat>,
    selectedSeatIds: List<Long>,
    labelWidth: Dp,
    seatSize: Dp,
    seatGap: Dp,
    aisleGap: Dp,
    showSeatNumbers: Boolean,
    onSeatClick: (Seat) -> Unit
) {
    val isPremiumRow = row in listOf("E", "F", "G")

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isPremiumRow) {
                    Brush.horizontalGradient(
                        colors = listOf(
                            AccentPurple.copy(alpha = 0.08f),
                            AccentPurple.copy(alpha = 0.03f)
                        )
                    )
                } else {
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent
                        )
                    )
                }
            )
            .border(
                width = if (isPremiumRow) 1.dp else 0.dp,
                color = if (isPremiumRow) AccentPurple.copy(alpha = 0.14f) else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            RowLabel(row = row, width = labelWidth)

            rowSeats.forEachIndexed { index, seat ->
                if (index > 0 && index % 10 == 0) {
                    Spacer(modifier = Modifier.width(aisleGap))
                }

                SeatBox(
                    seat = seat,
                    selected = selectedSeatIds.contains(seat.id),
                    size = seatSize,
                    showNumber = showSeatNumbers,
                    onClick = {
                        onSeatClick(seat)
                    }
                )

                if (index != rowSeats.lastIndex) {
                    Spacer(modifier = Modifier.width(seatGap))
                }
            }

            RowLabel(row = row, width = labelWidth)
        }
    }
}

@Composable
private fun RowLabel(
    row: String,
    width: Dp
) {
    Text(
        modifier = Modifier.width(width),
        text = row,
        color = TextMutedDark.copy(alpha = 0.82f),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Black,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun SeatBox(
    seat: Seat,
    selected: Boolean,
    size: Dp,
    showNumber: Boolean,
    onClick: () -> Unit
) {
    val fillColor = when {
        selected -> PrimaryBlue
        seat.status == SeatStatus.PENDING -> WarningOrange.copy(alpha = 0.82f)
        seat.status == SeatStatus.CONFIRMED -> Color(0xFF475569)
        seat.status == SeatStatus.DISABLED -> Color(0xFF1B2433)
        seat.type == SeatType.VIP -> AccentPurple.copy(alpha = 0.2f)
        seat.type == SeatType.PREMIUM -> AccentPurple.copy(alpha = 0.12f)
        else -> Color.Transparent
    }

    val borderColor = when {
        selected -> PrimaryBlue
        seat.status == SeatStatus.AVAILABLE -> Color(0xFF334155)
        seat.status == SeatStatus.PENDING -> WarningOrange
        seat.status == SeatStatus.CONFIRMED -> Color(0xFF64748B)
        seat.status == SeatStatus.DISABLED -> Color(0xFF263247)
        seat.type == SeatType.VIP -> AccentPurple.copy(alpha = 0.45f)
        seat.type == SeatType.PREMIUM -> AccentPurple.copy(alpha = 0.3f)
        else -> Color(0xFF334155)
    }

    val textColor = when {
        selected -> Color(0xFF001A24)
        seat.status == SeatStatus.CONFIRMED -> TextSecondaryDark.copy(alpha = 0.72f)
        seat.status == SeatStatus.DISABLED -> TextMutedDark.copy(alpha = 0.58f)
        else -> TextPrimaryDark
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape((size * 0.28f).coerceAtLeast(3.dp)))
            .background(fillColor)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape((size * 0.28f).coerceAtLeast(3.dp))
            )
            .clickable(enabled = seat.status == SeatStatus.AVAILABLE) {
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        if (showNumber) {
            Text(
                text = seat.number.toString(),
                color = textColor,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )
        }
    }
}

private fun rowSortKey(row: String): Int {
    return row.uppercase().fold(0) { acc, char ->
        if (char in 'A'..'Z') acc * 26 + (char - 'A' + 1) else acc
    }
}

@Composable
private fun SeatLegend() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, BorderDark)
    ) {
        FlowRow(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            LegendItem("Available", Color.Transparent, Color(0xFF334155))
            LegendItem("Selected", PrimaryBlue, PrimaryBlue)
            LegendItem("Pending", WarningOrange, WarningOrange)
            LegendItem("Sold", Color(0xFF64748B), Color(0xFF64748B))
            LegendItem("Disabled", Color(0xFF1B2433), Color(0xFF263247))
        }
    }
}

@Composable
private fun LegendItem(
    label: String,
    color: Color,
    borderColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(15.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(color)
                .border(
                    width = 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(5.dp)
                )
        )

        Text(
            text = label,
            color = TextSecondaryDark,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SeatRulesCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = AccentPurple.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, AccentPurple.copy(alpha = 0.18f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(AccentPurple.copy(alpha = 0.7f))
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Rows E–G are Premium",
                    color = AccentPurple.copy(alpha = 0.92f),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    text = "You can select up to 8 seats per reservation.",
                    color = TextSecondaryDark,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
private fun ReservationSummary(
    selectedCount: Int,
    selectedLabels: String,
    totalPrice: Int,
    enabled: Boolean,
    onReserveClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 12.dp,
                end = 12.dp,
                bottom = 12.dp
            ),
        shape = RoundedCornerShape(26.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, BorderStrongDark),
        shadowElevation = 12.dp
    ) {
        Column(
            modifier = Modifier.padding(
                start = 16.dp,
                top = 14.dp,
                end = 16.dp,
                bottom = 16.dp
            )
        ) {
            if (enabled) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 11.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Selected seats",
                            color = TextMutedDark,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = selectedLabels,
                            color = TextPrimaryDark,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "$selectedCount seats",
                            color = TextMutedDark,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "\$$totalPrice.00",
                            color = PrimaryBlue,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    onClick = onReserveClick,
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color(0xFF001A24)
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        PrimaryBlue,
                                        PrimaryBlueDark
                                    )
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Reserve Seats",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Select up to 8 seats to continue",
                        color = TextSecondaryDark,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Available, pending and sold states are separated per screening.",
                        color = TextMutedDark,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}
