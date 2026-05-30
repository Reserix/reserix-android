package com.athenialabs.reserix.core.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.athenialabs.reserix.ui.theme.AccentPurple
import com.athenialabs.reserix.ui.theme.BackgroundDark
import com.athenialabs.reserix.ui.theme.BackgroundDarkElevated
import com.athenialabs.reserix.ui.theme.BorderDark
import com.athenialabs.reserix.ui.theme.BorderStrongDark
import com.athenialabs.reserix.ui.theme.PrimaryBlue
import com.athenialabs.reserix.ui.theme.PrimaryBlueDark
import com.athenialabs.reserix.ui.theme.SurfaceDark
import com.athenialabs.reserix.ui.theme.SurfaceMutedDark
import com.athenialabs.reserix.ui.theme.SurfaceVariantDark
import com.athenialabs.reserix.ui.theme.TextMutedDark
import com.athenialabs.reserix.ui.theme.TextSecondaryDark

val ReserixBackgroundBrush = Brush.verticalGradient(
    colors = listOf(
        BackgroundDark,
        BackgroundDarkElevated,
        BackgroundDark
    )
)

val ReserixPrimaryBrush = Brush.linearGradient(
    colors = listOf(
        PrimaryBlue,
        PrimaryBlueDark
    )
)

val ReserixHeroBrush = Brush.linearGradient(
    colors = listOf(
        PrimaryBlue.copy(alpha = 0.18f),
        AccentPurple.copy(alpha = 0.18f),
        Color.Transparent
    )
)

fun Modifier.reserixScreenBackground(): Modifier {
    return this.background(ReserixBackgroundBrush)
}

fun Modifier.reserixBorder(
    cornerRadius: Dp = 18.dp,
    color: Color = BorderDark
): Modifier {
    return this.border(
        width = 1.dp,
        color = color,
        shape = RoundedCornerShape(cornerRadius)
    )
}

@Composable
fun ReserixScreenSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .reserixScreenBackground()
    ) {
        content()
    }
}

@Composable
fun ReserixCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    containerColor: Color = SurfaceDark,
    borderColor: Color = BorderDark,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.border(
            border = BorderStroke(1.dp, borderColor),
            shape = RoundedCornerShape(cornerRadius)
        ),
        shape = RoundedCornerShape(cornerRadius),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

@Composable
fun ReserixMutedPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(SurfaceVariantDark)
            .border(1.dp, BorderDark, RoundedCornerShape(cornerRadius))
            .padding(contentPadding)
    ) {
        content()
    }
}

@Composable
fun ReserixPrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    onClick: () -> Unit
) {
    Button(
        modifier = modifier.height(52.dp),
        enabled = enabled,
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = SurfaceVariantDark,
            contentColor = Color(0xFF001A24),
            disabledContentColor = TextMutedDark
        ),
        contentPadding = PaddingValues(0.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(
                    brush = if (enabled) {
                        ReserixPrimaryBrush
                    } else {
                        Brush.linearGradient(listOf(SurfaceVariantDark, SurfaceVariantDark))
                    },
                    shape = RoundedCornerShape(16.dp)
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }

            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun ReserixSecondaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    onClick: () -> Unit
) {
    OutlinedButton(
        modifier = modifier.height(50.dp),
        enabled = enabled,
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderStrongDark),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SurfaceMutedDark,
            contentColor = PrimaryBlue,
            disabledContainerColor = SurfaceVariantDark,
            disabledContentColor = TextMutedDark
        ),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun ReserixChip(
    text: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    leadingIcon: ImageVector? = null
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) PrimaryBlue.copy(alpha = 0.15f) else SurfaceVariantDark)
            .border(
                width = 1.dp,
                color = if (selected) PrimaryBlue.copy(alpha = 0.45f) else BorderDark,
                shape = RoundedCornerShape(999.dp)
            )
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(13.dp),
                tint = if (selected) PrimaryBlue else TextSecondaryDark
            )
            Spacer(modifier = Modifier.width(5.dp))
        }

        Text(
            text = text,
            color = if (selected) PrimaryBlue else TextSecondaryDark,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun LiveDot(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(PrimaryBlue.copy(alpha = 0.10f))
            .border(1.dp, PrimaryBlue.copy(alpha = 0.18f), RoundedCornerShape(999.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(PrimaryBlue, CircleShape)
        )
        Text(
            text = "LIVE",
            color = PrimaryBlue,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
fun ReserixHeaderIcon(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ReserixHeroBrush)
            .border(1.dp, PrimaryBlue.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
            .padding(horizontal = 9.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
fun SectionTitle(
    title: String,
    action: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.width(8.dp))
        Spacer(modifier = Modifier.weight(1f))

        if (action != null) {
            Text(
                text = action,
                style = MaterialTheme.typography.labelMedium,
                color = PrimaryBlue,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
