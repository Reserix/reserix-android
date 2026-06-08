package com.athenialabs.reserix.ui.movies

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.EventSeat
import androidx.compose.material.icons.rounded.LocalMovies
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Theaters
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.athenialabs.reserix.core.design.EmptyView
import com.athenialabs.reserix.core.design.ReserixPrimaryButton
import com.athenialabs.reserix.domain.model.Movie
import com.athenialabs.reserix.domain.model.Screening
import com.athenialabs.reserix.domain.model.SeatType
import com.athenialabs.reserix.domain.model.priceFor
import com.athenialabs.reserix.ui.movies.component.StickyBookingBar
import com.athenialabs.reserix.ui.theme.BackgroundDark
import com.athenialabs.reserix.ui.theme.BorderDark
import com.athenialabs.reserix.ui.theme.BorderStrongDark
import com.athenialabs.reserix.ui.theme.PrimaryBlue
import com.athenialabs.reserix.ui.theme.SurfaceDark
import com.athenialabs.reserix.ui.theme.SurfaceMutedDark
import com.athenialabs.reserix.ui.theme.SurfaceVariantDark
import com.athenialabs.reserix.ui.theme.TextMutedDark
import com.athenialabs.reserix.ui.theme.TextPrimaryDark
import com.athenialabs.reserix.ui.theme.TextSecondaryDark
import java.util.Locale

@Composable
fun MovieDetailScreen(
    movie: Movie,
    screenings: List<Screening>,
    onSelectSeats: (Long) -> Unit
) {
    val firstScreening = screenings.firstOrNull()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        PrimaryBlue.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    radius = 980f
                )
            )
    ) {
        Box(
            modifier = Modifier
                .size(280.dp)
                .align(Alignment.TopEnd)
                .offset(x = 92.dp, y = (-120).dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            PrimaryBlue.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        radius = 400f
                    ),
                    shape = CircleShape
                )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                bottom = if (firstScreening != null) 108.dp else 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                MovieHeroDetail(movie = movie)
            }

            item {
                DetailContentPadding {
                    MovieDescriptionCard(movie = movie)
                }
            }

            item {
                DetailContentPadding {
                    MovieInfoCard(movie = movie)
                }
            }

            item {
                DetailContentPadding {
                    SectionTitle(
                        title = "Available Screenings",
                        subtitle = "Choose a time and continue to seat selection."
                    )
                }
            }

            if (screenings.isEmpty()) {
                item {
                    DetailContentPadding {
                        EmptyView(
                            title = "No screenings available",
                            message = "This movie does not have active screenings yet."
                        )
                    }
                }
            } else {
                items(
                    items = screenings,
                    key = { it.id }
                ) { screening ->
                    DetailContentPadding {
                        ScreeningCard(
                            screening = screening,
                            onSelectSeats = { onSelectSeats(screening.id) }
                        )
                    }
                }
            }
        }

        if (firstScreening != null) {
            StickyBookingBar(
                price = firstScreening.minPrice,
                availableSeats = firstScreening.availableSeats,
                onBookClick = {
                    onSelectSeats(firstScreening.id)
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun DetailContentPadding(
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        content()
    }
}

@Composable
private fun MovieHeroDetail(
    movie: Movie
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(318.dp)
    ) {
        AsyncImage(
            model = movie.posterUrl,
            contentDescription = movie.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            BackgroundDark.copy(alpha = 0.15f),
                            BackgroundDark.copy(alpha = 0.38f),
                            BackgroundDark.copy(alpha = 0.98f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DetailPill(
                text = movie.genre,
                selected = true
            )
            DetailPill(text = movie.ageRating)
            DetailPill(text = movie.language)
        }

        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp),
            shape = RoundedCornerShape(999.dp),
            color = BackgroundDark.copy(alpha = 0.70f),
            border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.24f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFC857),
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = String.format(Locale.US, "%.1f", movie.rating),
                    color = TextPrimaryDark,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Black
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, end = 16.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(
                text = movie.title,
                color = TextPrimaryDark,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeroMeta(
                    icon = Icons.Rounded.LocalMovies,
                    text = movie.releaseYear.toString()
                )
                HeroMeta(
                    icon = Icons.Rounded.AccessTime,
                    text = formatDuration(movie.durationMinutes)
                )
                HeroMeta(
                    icon = Icons.Rounded.Theaters,
                    text = "Premium"
                )
            }
        }
    }
}

@Composable
private fun MovieDescriptionCard(
    movie: Movie
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderDark, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = SurfaceDark.copy(alpha = 0.94f)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionTitle(title = "Storyline")

            Text(
                text = movie.description,
                color = TextSecondaryDark,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = MaterialTheme.typography.bodyMedium.lineHeight,
                maxLines = if (expanded) Int.MAX_VALUE else 3,
                overflow = if (expanded) TextOverflow.Clip else TextOverflow.Ellipsis
            )

            Text(
                text = if (expanded) "Show less" else "Read more",
                modifier = Modifier.clickable { expanded = !expanded },
                color = PrimaryBlue,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun MovieInfoCard(
    movie: Movie
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderDark, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = SurfaceDark.copy(alpha = 0.94f)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InfoTile(
                    label = "Director",
                    value = movie.director,
                    modifier = Modifier.weight(1f)
                )
                InfoTile(
                    label = "Language",
                    value = movie.language,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InfoTile(
                    label = "Duration",
                    value = formatDuration(movie.durationMinutes),
                    modifier = Modifier.weight(1f)
                )
                InfoTile(
                    label = "Age Rating",
                    value = movie.ageRating,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun InfoTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceMutedDark)
            .border(1.dp, BorderDark, RoundedCornerShape(18.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label.uppercase(),
            color = TextMutedDark,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Black,
            maxLines = 1
        )
        Text(
            text = value,
            color = TextPrimaryDark,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SectionTitle(
    title: String,
    subtitle: String? = null
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = title,
            color = TextPrimaryDark,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black
        )

        if (subtitle != null) {
            Text(
                text = subtitle,
                color = TextMutedDark,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun DetailPill(
    text: String,
    selected: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) PrimaryBlue.copy(alpha = 0.16f) else SurfaceVariantDark.copy(alpha = 0.82f),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) PrimaryBlue.copy(alpha = 0.30f) else BorderDark
        )
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            color = if (selected) PrimaryBlue else TextSecondaryDark,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Black,
            maxLines = 1
        )
    }
}

@Composable
private fun HeroMeta(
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
            tint = TextMutedDark,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = text,
            color = TextSecondaryDark,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ScreeningCard(
    screening: Screening,
    onSelectSeats: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        PrimaryBlue.copy(alpha = 0.28f),
                        BorderDark
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceDark.copy(alpha = 0.94f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = screening.theaterName,
                        color = TextPrimaryDark,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = screening.roomName,
                        color = TextMutedDark,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                StatusPill(text = "SCHEDULED")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScreeningMeta(
                    icon = Icons.Rounded.AccessTime,
                    text = screeningDatePart(screening.startTime),
                    modifier = Modifier.weight(1f)
                )
                ScreeningMeta(
                    icon = Icons.Rounded.AccessTime,
                    text = screeningTimePart(screening.startTime),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScreeningMeta(
                    icon = Icons.Rounded.EventSeat,
                    text = "${screening.availableSeats} seats left",
                    highlighted = true,
                    modifier = Modifier.weight(1f)
                )
                ScreeningMeta(
                    icon = Icons.Rounded.Place,
                    text = "From \$${screening.minPrice}",
                    highlighted = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PricePill("Std", screening.priceFor(SeatType.STANDARD))
                PricePill("Prm", screening.priceFor(SeatType.PREMIUM))
                PricePill("VIP", screening.priceFor(SeatType.VIP))
                Spacer(modifier = Modifier.weight(1f))
            }

            ReserixPrimaryButton(
                text = "Select Seats",
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = Icons.Rounded.EventSeat,
                onClick = onSelectSeats
            )
        }
    }
}

@Composable
private fun ScreeningMeta(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceMutedDark)
            .border(1.dp, BorderDark, RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (highlighted) PrimaryBlue else TextMutedDark,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = text,
            color = if (highlighted) PrimaryBlue else TextSecondaryDark,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PricePill(
    label: String,
    price: Int
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = SurfaceVariantDark,
        border = BorderStroke(1.dp, BorderDark)
    ) {
        Text(
            text = "$label \$$price",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            color = TextSecondaryDark,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun StatusPill(
    text: String
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = PrimaryBlue.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.25f))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            color = PrimaryBlue,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Black
        )
    }
}

private fun formatDuration(minutes: Int): String {
    val hours = minutes / 60
    val remainingMinutes = minutes % 60
    return if (hours > 0) {
        "${hours}h ${remainingMinutes}m"
    } else {
        "${remainingMinutes}m"
    }
}

private fun screeningDatePart(startTime: String): String {
    return startTime.substringBefore(" · ").ifBlank { startTime }
}

private fun screeningTimePart(startTime: String): String {
    return startTime.substringAfter(" · ", missingDelimiterValue = startTime)
}
