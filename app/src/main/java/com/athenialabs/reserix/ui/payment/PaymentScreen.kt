package com.athenialabs.reserix.ui.payment

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import kotlinx.coroutines.launch

@Composable
fun PaymentScreen(
    movieTitle: String,
    theaterName: String,
    roomName: String,
    startTime: String,
    seatLabels: String,
    totalPrice: Int,
    onCancel: () -> Unit,
    onPaymentSuccess: () -> Unit,
    onPaymentFailed: () -> Unit
) {
    var selectedMethod by remember { mutableStateOf("Card") }
    var isProcessing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun runAfterDemoProcessing(action: () -> Unit) {
        if (isProcessing) return

        scope.launch {
            isProcessing = true
            delay(650)
            action()
        }
    }

    BackHandler(enabled = !isProcessing) {
        onCancel()
    }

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
                        text = "Checkout",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = "Review the locked seats and confirm the demo payment.",
                        color = Color(0xFF8C9BB5),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            item {
                PaymentCardPreview(
                    selectedMethod = selectedMethod
                )
            }

            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x6633E6FF),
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
                        verticalArrangement = Arrangement.spacedBy(17.dp)
                    ) {
                        SectionHeader(
                            icon = Icons.Rounded.ReceiptLong,
                            title = "Reservation Summary"
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color(0xFF090D18))
                                .border(1.dp, Color(0xFF263247), RoundedCornerShape(22.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(13.dp)
                        ) {
                            PaymentLine("Movie", movieTitle)
                            PaymentLine("Theater", "$theaterName · $roomName")
                            PaymentLine("Time", startTime)
                            PaymentLine("Seats", seatLabels.replace(",", ", "))
                            PaymentLine("Total", "$$totalPrice", highlight = true)
                        }

                        SectionHeader(
                            icon = Icons.Rounded.Payments,
                            title = "Payment Method"
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            PaymentMethodRow(
                                title = "Demo Card",
                                subtitle = "•••• 4242 · instant confirmation",
                                selected = selectedMethod == "Card",
                                onClick = { selectedMethod = "Card" }
                            )

                            PaymentMethodRow(
                                title = "Cinema Wallet",
                                subtitle = "Mock balance for UI testing",
                                selected = selectedMethod == "Wallet",
                                onClick = { selectedMethod = "Wallet" }
                            )
                        }

                        SecurePaymentNotice()

                        Button(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(18.dp),
                            enabled = !isProcessing,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF00D4FF),
                                contentColor = Color(0xFF071018),
                                disabledContainerColor = Color(0xFF1B3143),
                                disabledContentColor = Color(0xFF8C9BB5)
                            ),
                            onClick = {
                                runAfterDemoProcessing(onPaymentSuccess)
                            }
                        ) {
                            if (isProcessing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color(0xFF00D4FF),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Payments,
                                    contentDescription = null
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isProcessing) "Processing..." else "Confirm Payment",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        OutlinedActionButton(
                            text = "Simulate Failure",
                            icon = Icons.Rounded.ErrorOutline,
                            warning = true,
                            enabled = !isProcessing,
                            onClick = {
                                runAfterDemoProcessing(onPaymentFailed)
                            }
                        )

                        OutlinedActionButton(
                            text = "Cancel Payment",
                            icon = Icons.Rounded.CreditCard,
                            warning = false,
                            enabled = !isProcessing,
                            onClick = onCancel
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentCardPreview(
    selectedMethod: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(168.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF111B38),
                        Color(0xFF092337),
                        Color(0xFF071018)
                    )
                )
            )
            .border(1.dp, Color(0x5533E6FF), RoundedCornerShape(30.dp))
            .padding(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0x2200D4FF))
                            .border(1.dp, Color(0x5500D4FF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CreditCard,
                            contentDescription = null,
                            tint = Color(0xFF00D4FF),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Reserix Pay",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = selectedMethod,
                            color = Color(0xFF8C9BB5),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = Color(0xFF34D399)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "••••  ••••  ••••  4242",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black
                )

                Text(
                    text = "Demo checkout · no real charge",
                    color = Color(0xFF9AA6BA),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(
    icon: ImageVector,
    title: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF00D4FF),
            modifier = Modifier.size(21.dp)
        )

        Text(
            text = title,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun PaymentMethodRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) Color(0x2200D4FF) else Color(0xFF090D18))
            .border(
                width = 1.dp,
                color = if (selected) Color(0x6600D4FF) else Color(0xFF263247),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(if (selected) Color(0xFF00D4FF) else Color.Transparent)
                .border(
                    width = 2.dp,
                    color = if (selected) Color(0xFF00D4FF) else Color(0xFF64748B),
                    shape = CircleShape
                )
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                color = Color.White,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = subtitle,
                color = Color(0xFF8C9BB5),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun PaymentLine(
    label: String,
    value: String,
    highlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            color = Color(0xFF8C9BB5),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = value,
            color = if (highlight) Color(0xFF00D4FF) else Color.White,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (highlight) FontWeight.Black else FontWeight.SemiBold
        )
    }
}

@Composable
private fun SecurePaymentNotice() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color(0x2200D4FF),
        border = BorderStroke(1.dp, Color(0x5533E6FF))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = Color(0xFF00D4FF)
            )

            Text(
                text = "Secure demo checkout · no real payment is charged",
                color = Color(0xFF9AA6BA),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun OutlinedActionButton(
    text: String,
    icon: ImageVector,
    warning: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    OutlinedButton(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(18.dp),
        enabled = enabled,
        border = BorderStroke(1.dp, if (warning) Color(0x66EF4444) else Color(0x5533E6FF)),
        onClick = onClick
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (warning) Color(0xFFFCA5A5) else Color.White
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            color = if (warning) Color(0xFFFCA5A5) else Color.White,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
