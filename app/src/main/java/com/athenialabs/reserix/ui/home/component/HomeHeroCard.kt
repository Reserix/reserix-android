package com.athenialabs.reserix.ui.home.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun HomeHeroCard(
    onBrowseMovies: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(370.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(Color(0xFF0D1120))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x8833E6FF),
                        Color(0x332054FF),
                        Color(0x22263247)
                    )
                ),
                shape = RoundedCornerShape(32.dp)
            )
    ) {
        Box(
            modifier = Modifier
                .size(260.dp)
                .align(Alignment.TopEnd)
                .offset(x = 74.dp, y = (-62).dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x6600D4FF),
                            Color(0x222054FF),
                            Color.Transparent
                        ),
                        radius = 360f
                    ),
                    shape = CircleShape
                )
        )

        Box(
            modifier = Modifier
                .size(210.dp)
                .align(Alignment.CenterStart)
                .offset(x = (-92).dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x558B5CF6),
                            Color(0x112054FF),
                            Color.Transparent
                        ),
                        radius = 330f
                    ),
                    shape = CircleShape
                )
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x1100D4FF),
                            Color(0x6607090F),
                            Color(0xFF07090F)
                        )
                    )
                )
        )

        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(18.dp),
            shape = RoundedCornerShape(999.dp),
            color = Color(0xCC07090F),
            border = BorderStroke(1.dp, Color(0x5533E6FF))
        ) {
            Text(
                text = "NOW SHOWING",
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                color = Color(0xFF00D4FF),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(18.dp),
            shape = RoundedCornerShape(999.dp),
            color = Color(0x2200D4FF),
            border = BorderStroke(1.dp, Color(0x5533E6FF))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFC857)
                )

                Text(
                    text = "8.4",
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-10).dp)
                .size(76.dp)
                .clip(CircleShape)
                .background(Color(0xAA07090F))
                .border(
                    width = 1.dp,
                    color = Color(0x6633E6FF),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(34.dp),
                tint = Color.White
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Text(
                text = "STELLAR COLLAPSE",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeroMetaPill("SCI-FI")
                HeroMetaPill("142 MIN")
                HeroMetaPill("IMAX")
            }

            Text(
                text = "Lock your seats in real time before the show sells out.",
                color = Color(0xFF9AA6BA),
                style = MaterialTheme.typography.bodyMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00D4FF),
                        contentColor = Color(0xFF071018)
                    ),
                    onClick = onBrowseMovies
                ) {
                    Text(
                        text = "Book Tickets",
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                OutlinedButton(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, Color(0x5533E6FF)),
                    onClick = onBrowseMovies
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White
                    )

                    Text(
                        text = "Trailer",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroMetaPill(
    text: String
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = Color(0x2200D4FF),
        border = BorderStroke(1.dp, Color(0x5533E6FF))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            color = Color(0xFF00D4FF),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
    }
}