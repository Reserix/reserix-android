package com.athenialabs.reserix.ui.payment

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
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.EventSeat
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalMovies
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Schedule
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

@Composable
fun PaymentFailedScreen(
    movieTitle: String,
    theaterName: String,
    roomName: String,
    startTime: String,
    seatLabels: String,
    totalPrice: Int,
    onChooseSeatsAgain: () -> Unit,
    onBackHome: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07090F))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0x33EF4444),
                        Color.Transparent
                    ),
                    radius = 920f
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x66EF4444),
                                    Color(0x22263247)
                                )
                            ),
                            shape = RoundedCornerShape(34.dp)
                        ),
                    shape = RoundedCornerShape(34.dp),
                    color = Color(0xFF0D1120)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .clip(CircleShape)
                                .background(Color(0x22EF4444))
                                .border(1.dp, Color(0x66EF4444), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(44.dp)
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(
                                text = "Payment Failed",
                                color = Color.White,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black
                            )

                            Text(
                                text = "No ticket was issued. The selected seats were released, but you can retry the same screening immediately.",
                                color = Color(0xFF9AA6BA),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0x22EF4444),
                            border = BorderStroke(1.dp, Color(0x66EF4444))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Payments,
                                    contentDescription = null,
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "NOT CHARGED · $$totalPrice",
                                    color = Color(0xFFFCA5A5),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        FailedSummaryCard(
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
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF00D4FF),
                                contentColor = Color(0xFF071018)
                            ),
                            onClick = onChooseSeatsAgain
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EventSeat,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Choose Seats Again",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        OutlinedButton(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, Color(0x5533E6FF)),
                            onClick = onBackHome
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Home,
                                contentDescription = null,
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Back Home",
                                color = Color.White,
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
private fun FailedSummaryCard(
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
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF090D18))
            .border(1.dp, Color(0xFF263247), RoundedCornerShape(24.dp))
            .padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        FailedInfoLine(Icons.Rounded.LocalMovies, "Movie", movieTitle)
        FailedInfoLine(Icons.Rounded.Place, "Cinema", "$theaterName · $roomName")
        FailedInfoLine(Icons.Rounded.Schedule, "Time", startTime)
        FailedInfoLine(Icons.Rounded.EventSeat, "Released Seats", seatLabels.replace(",", ", "))
        FailedInfoLine(Icons.Rounded.Payments, "Amount", "$$totalPrice", highlight = true)
    }
}

@Composable
private fun FailedInfoLine(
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
            tint = if (highlight) Color(0xFFFCA5A5) else Color(0xFF8C9BB5),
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
                color = if (highlight) Color(0xFFFCA5A5) else Color.White,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
