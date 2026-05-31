package com.athenialabs.reserix.ui.movies

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.LocalMovies
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.athenialabs.reserix.core.design.EmptyView
import com.athenialabs.reserix.core.design.ErrorView
import com.athenialabs.reserix.core.design.LoadingView
import com.athenialabs.reserix.core.design.LiveDot
import com.athenialabs.reserix.domain.model.Movie
import com.athenialabs.reserix.ui.movies.component.MoviePosterCard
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
fun MoviesScreen(
    movies: List<Movie>,
    isLoading: Boolean = false,
    isRefreshing: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    onMovieClick: (Long) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedGenre by remember { mutableStateOf("All") }
    var selectedSort by remember { mutableStateOf(MovieSort.Newest) }

    val genres = remember(movies) {
        listOf("All") + movies.map { it.genre }.distinct().sorted()
    }

    if (movies.isEmpty() && isLoading) {
        MoviesStateShell {
            LoadingView(message = "Loading movies...")
        }
        return
    }

    if (movies.isEmpty() && errorMessage != null) {
        MoviesStateShell {
            ErrorView(
                message = errorMessage,
                onRetry = onRetry
            )
        }
        return
    }

    val filteredMovies = remember(movies, query, selectedGenre, selectedSort) {
        movies
            .filter { movie ->
                val normalizedQuery = query.trim()
                val matchesQuery = normalizedQuery.isBlank() ||
                        movie.title.contains(normalizedQuery, ignoreCase = true) ||
                        movie.genre.contains(normalizedQuery, ignoreCase = true) ||
                        movie.director.contains(normalizedQuery, ignoreCase = true)
                val matchesGenre = selectedGenre == "All" || movie.genre == selectedGenre
                matchesQuery && matchesGenre
            }
            .let { result ->
                when (selectedSort) {
                    MovieSort.Newest -> result.sortedWith(compareByDescending<Movie> { it.releaseYear }.thenByDescending { it.id })
                    MovieSort.Rating -> result.sortedByDescending { it.rating }
                    MovieSort.Duration -> result.sortedByDescending { it.durationMinutes }
                }
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        PrimaryBlue.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    radius = 900f
                )
            )
    ) {
        LazyVerticalGrid(
            modifier = Modifier.fillMaxSize(),
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = 28.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(span = { GridItemSpan(2) }) {
                MoviesHeaderCard(
                    totalMovies = movies.size,
                    visibleMovies = filteredMovies.size,
                    topRated = movies.maxByOrNull { it.rating }
                )
            }

            if (isRefreshing) {
                item(span = { GridItemSpan(2) }) {
                    RefreshNotice(text = "Updating movies...")
                }
            }

            item(span = { GridItemSpan(2) }) {
                SearchBox(
                    value = query,
                    onValueChange = { query = it }
                )
            }

            item(span = { GridItemSpan(2) }) {
                HorizontalSelector(
                    items = MovieSort.values().toList(),
                    selectedItem = selectedSort,
                    label = { it.label },
                    leadingIcon = {
                        when (it) {
                            MovieSort.Newest -> Icons.Rounded.LocalMovies
                            MovieSort.Rating -> Icons.Rounded.Star
                            MovieSort.Duration -> Icons.Rounded.AccessTime
                        }
                    },
                    onSelect = { selectedSort = it }
                )
            }

            item(span = { GridItemSpan(2) }) {
                HorizontalSelector(
                    items = genres,
                    selectedItem = selectedGenre,
                    label = { it },
                    onSelect = { selectedGenre = it }
                )
            }

            item(span = { GridItemSpan(2) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Now Showing",
                        color = TextPrimaryDark,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = "${filteredMovies.size} found",
                        color = TextMutedDark,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (filteredMovies.isEmpty()) {
                item(span = { GridItemSpan(2) }) {
                    EmptyView(
                        title = "No movies found",
                        message = "Try another keyword, genre, or sort option."
                    )
                }
            } else {
                items(
                    items = filteredMovies,
                    key = { movie -> movie.id }
                ) { movie ->
                    MoviePosterCard(
                        movie = movie,
                        onClick = { onMovieClick(movie.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MoviesStateShell(
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun RefreshNotice(
    text: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceMutedDark.copy(alpha = 0.84f),
        border = BorderStroke(1.dp, BorderDark)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiveDot()
            Text(
                text = text,
                color = TextMutedDark,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private enum class MovieSort(
    val label: String
) {
    Newest("Newest"),
    Rating("Rating"),
    Duration("Duration")
}

@Composable
private fun MoviesHeaderCard(
    totalMovies: Int,
    visibleMovies: Int,
    topRated: Movie?
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        PrimaryBlue.copy(alpha = 0.45f),
                        BorderDark
                    )
                ),
                shape = RoundedCornerShape(28.dp)
            ),
        shape = RoundedCornerShape(28.dp),
        color = SurfaceDark.copy(alpha = 0.92f)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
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
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HeaderIcon()
                        LiveDot()
                    }

                    Text(
                        text = "Choose your next cinema night",
                        color = TextPrimaryDark,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "Browse curated releases, compare ratings, and reserve premium seats in seconds.",
                        color = TextSecondaryDark,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeaderStat(
                    label = "Movies",
                    value = totalMovies.toString(),
                    modifier = Modifier.weight(1f)
                )
                HeaderStat(
                    label = "Visible",
                    value = visibleMovies.toString(),
                    modifier = Modifier.weight(1f)
                )
                HeaderStat(
                    label = "Top rated",
                    value = topRated?.rating?.let { String.format(Locale.US, "%.1f", it) } ?: "--",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HeaderIcon() {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        PrimaryBlue.copy(alpha = 0.28f),
                        Color(0xFF6D28D9).copy(alpha = 0.22f)
                    )
                )
            )
            .border(1.dp, PrimaryBlue.copy(alpha = 0.20f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.LocalMovies,
            contentDescription = null,
            tint = PrimaryBlue,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun HeaderStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceMutedDark)
            .border(1.dp, BorderDark, RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            color = TextPrimaryDark,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Black,
            maxLines = 1
        )
        Text(
            text = label,
            color = TextMutedDark,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SearchBox(
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = TextMutedDark
            )
        },
        placeholder = {
            Text(
                text = "Search movies, genres, directors…",
                color = TextMutedDark
            )
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = TextPrimaryDark,
            unfocusedTextColor = TextPrimaryDark,
            cursorColor = PrimaryBlue,
            focusedBorderColor = PrimaryBlue.copy(alpha = 0.60f),
            unfocusedBorderColor = BorderStrongDark,
            focusedContainerColor = SurfaceMutedDark,
            unfocusedContainerColor = SurfaceMutedDark
        )
    )
}

@Composable
private fun <T> HorizontalSelector(
    items: List<T>,
    selectedItem: T,
    label: (T) -> String,
    leadingIcon: ((T) -> ImageVector)? = null,
    onSelect: (T) -> Unit
) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { item ->
            SelectableChip(
                text = label(item),
                selected = item == selectedItem,
                leadingIcon = leadingIcon?.invoke(item),
                onClick = { onSelect(item) }
            )
        }
        Spacer(modifier = Modifier.size(2.dp))
    }
}

@Composable
private fun SelectableChip(
    text: String,
    selected: Boolean,
    leadingIcon: ImageVector? = null,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(999.dp),
        color = if (selected) PrimaryBlue.copy(alpha = 0.15f) else SurfaceVariantDark,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) PrimaryBlue.copy(alpha = 0.45f) else BorderDark
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (selected) PrimaryBlue else TextSecondaryDark,
                    modifier = Modifier.size(14.dp)
                )
            }

            Text(
                text = text,
                color = if (selected) PrimaryBlue else TextSecondaryDark,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
