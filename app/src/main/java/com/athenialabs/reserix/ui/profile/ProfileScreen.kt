package com.athenialabs.reserix.ui.profile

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.athenialabs.reserix.domain.model.Reservation
import com.athenialabs.reserix.domain.model.ReservationStatus

@Composable
fun ProfileScreen(
    username: String,
    email: String?,
    isSignedIn: Boolean,
    isDarkMode: Boolean,
    reservations: List<Reservation>,
    onThemeToggle: () -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onReservationsClick: () -> Unit,
    onSignOut: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07090F))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0x332054FF),
                        Color.Transparent
                    ),
                    radius = 900f
                )
            )
    ) {
        if (!isSignedIn) {
            GuestProfileContent(
                onLoginClick = onLoginClick,
                onRegisterClick = onRegisterClick
            )
        } else {
            SignedInProfileContent(
                username = username,
                email = email,
                isDarkMode = isDarkMode,
                reservations = reservations,
                onThemeToggle = onThemeToggle,
                onReservationsClick = onReservationsClick,
                onSignOut = onSignOut
            )
        }
    }
}

@Composable
private fun GuestProfileContent(
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(86.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF111827))
                .border(1.dp, Color(0xFF263247), RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = null,
                tint = Color(0xFF64748B),
                modifier = Modifier.size(38.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Not signed in",
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Black
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Sign in to manage reservations, tickets, and your cinema profile.",
            color = Color(0xFF8C9BB5),
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(17.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00D4FF),
                contentColor = Color(0xFF071018)
            ),
            onClick = onLoginClick
        ) {
            Text(
                text = "Sign In",
                fontWeight = FontWeight.Black
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(17.dp),
            border = BorderStroke(1.dp, Color(0x5533E6FF)),
            onClick = onRegisterClick
        ) {
            Text(
                text = "Create Account",
                color = Color(0xFF00D4FF),
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun SignedInProfileContent(
    username: String,
    email: String?,
    isDarkMode: Boolean,
    reservations: List<Reservation>,
    onThemeToggle: () -> Unit,
    onReservationsClick: () -> Unit,
    onSignOut: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        item {
            Text(
                text = "Profile",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black
            )
        }

        item {
            UserHeroCard(
                username = username,
                email = email
            )
        }

        item {
            ProfileStatsRow(reservations = reservations)
        }

        item {
            ProfileSectionCard {
                ProfileActionRow(
                    icon = Icons.Rounded.ConfirmationNumber,
                    title = "My Reservations",
                    subtitle = "View active bookings and tickets",
                    onClick = onReservationsClick
                )

                ProfileDivider()

                ProfileActionRow(
                    icon = Icons.Rounded.Security,
                    title = "Privacy & Security",
                    subtitle = "Account protection settings",
                    onClick = {}
                )

                ProfileDivider()

                ProfileActionRow(
                    icon = Icons.Rounded.Notifications,
                    title = "Notification Settings",
                    subtitle = "Seat holds, payments, and reminders",
                    onClick = {}
                )
            }
        }

        item {
            ProfileSectionCard {
                ProfileSwitchRow(
                    icon = Icons.Rounded.DarkMode,
                    title = "Dark Mode",
                    subtitle = "Keep the cinema UI in dark style",
                    checked = isDarkMode,
                    onCheckedChange = { onThemeToggle() }
                )

                ProfileDivider()

                ProfileSwitchRow(
                    icon = Icons.Rounded.Settings,
                    title = "Seat Status Alerts",
                    subtitle = "Notify when held seats change state",
                    checked = true,
                    onCheckedChange = {}
                )
            }
        }

        item {
            ProfileInfoCard(
                icon = Icons.Rounded.Email,
                title = "Account",
                value = email?.takeIf { it.isNotBlank() } ?: "No email linked"
            )
        }

        item {
            ProfileInfoCard(
                icon = Icons.Rounded.Shield,
                title = "About",
                value = "Reserix Cinema Reservation Platform"
            )
        }

        item {
            OutlinedButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(17.dp),
                border = BorderStroke(1.dp, Color(0x55EF4444)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color(0x14EF4444),
                    contentColor = Color(0xFFEF4444)
                ),
                onClick = onSignOut
            ) {
                Icon(
                    imageVector = Icons.Rounded.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sign Out",
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun UserHeroCard(
    username: String,
    email: String?
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0x6633E6FF),
                        Color(0x446D28D9),
                        Color(0x22263247)
                    )
                ),
                shape = RoundedCornerShape(30.dp)
            ),
        shape = RoundedCornerShape(30.dp),
        color = Color(0xFF0D1120)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0x2600D4FF),
                                Color(0x266D28D9)
                            )
                        )
                    )
                    .border(1.dp, Color(0x5533E6FF), RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = Color(0xFF00D4FF),
                    modifier = Modifier.size(30.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = username,
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = email?.takeIf { it.isNotBlank() } ?: "No email linked",
                    color = Color(0xFF8C9BB5),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0x2200D4FF),
                    border = BorderStroke(1.dp, Color(0x5533E6FF))
                ) {
                    Text(
                        text = "MEMBER",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        color = Color(0xFF00D4FF),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileStatsRow(
    reservations: List<Reservation>
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ProfileStatCard(
            modifier = Modifier.weight(1f),
            label = "Bookings",
            value = reservations.size.toString(),
            color = Color(0xFF00D4FF)
        )
        ProfileStatCard(
            modifier = Modifier.weight(1f),
            label = "Confirmed",
            value = reservations.count { it.status == ReservationStatus.CONFIRMED }.toString(),
            color = Color(0xFF34D399)
        )
        ProfileStatCard(
            modifier = Modifier.weight(1f),
            label = "Issues",
            value = reservations.count {
                it.status == ReservationStatus.CANCELED ||
                        it.status == ReservationStatus.EXPIRED ||
                        it.status == ReservationStatus.FAILED
            }.toString(),
            color = Color(0xFFEF4444)
        )
    }
}

@Composable
private fun ProfileStatCard(
    modifier: Modifier,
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
            modifier = Modifier.padding(vertical = 13.dp, horizontal = 8.dp),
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
private fun ProfileSectionCard(
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF0D1120),
        border = BorderStroke(1.dp, Color(0xFF263247))
    ) {
        Column {
            content()
        }
    }
}

@Composable
private fun ProfileActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileIconBox(icon = icon)

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = subtitle,
                color = Color(0xFF64748B),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
        }

        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = Color(0xFF475569),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun ProfileSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 15.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileIconBox(icon = icon)

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = subtitle,
                color = Color(0xFF64748B),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF00D4FF),
                uncheckedThumbColor = Color(0xFF94A3B8),
                uncheckedTrackColor = Color(0xFF1A1F30),
                uncheckedBorderColor = Color(0xFF263247)
            )
        )
    }
}

@Composable
private fun ProfileIconBox(
    icon: ImageVector
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x2200D4FF))
            .border(1.dp, Color(0x5533E6FF), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF00D4FF),
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun ProfileDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .padding(start = 66.dp)
            .background(Color(0xFF263247))
    )
}

@Composable
private fun ProfileInfoCard(
    icon: ImageVector,
    title: String,
    value: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF0D1120),
        border = BorderStroke(1.dp, Color(0xFF263247))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProfileIconBox(icon = icon)

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    text = value,
                    color = Color(0xFF8C9BB5),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
