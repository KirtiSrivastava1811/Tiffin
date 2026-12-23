package com.tiffin.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tiffin.app.analytics.Analytics
import com.tiffin.app.ui.theme.TiffinMuted
import com.tiffin.app.ui.theme.TiffinOnSurface
import com.tiffin.app.ui.theme.TiffinPaleGreen
import com.tiffin.app.ui.theme.TiffinPrimary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaywallScreen(
    kitchenName: String?,
    isPurchasing: Boolean,
    onBack: () -> Unit,
    onPurchase: () -> Unit,
    analytics: Analytics
) {
    LaunchedEffect(Unit) {
        analytics.trackPaywallViewed()
    }

    val recurringStart = remember { formatTwentyFourHoursFromNow() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {},
                actions = {
                    TextButton(onClick = onBack) {
                        Text("×", style = MaterialTheme.typography.titleLarge)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.size(24.dp))
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(TiffinPaleGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🍲", style = MaterialTheme.typography.headlineMedium)
            }
            Spacer(Modifier.size(14.dp))
            Text(
                text = "Tiffin Plus",
                style = MaterialTheme.typography.headlineMedium,
                color = TiffinPrimary
            )
            Text(
                text = "Unlock your daily meals",
                style = MaterialTheme.typography.bodyMedium,
                color = TiffinMuted
            )
            Spacer(Modifier.size(20.dp))
            Text(
                text = "₹1",
                style = MaterialTheme.typography.displayMedium,
                color = TiffinOnSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Charged today",
                style = MaterialTheme.typography.bodyLarge,
                color = TiffinMuted
            )
            Spacer(Modifier.size(12.dp))
            Text(
                text = "Then ₹249/month",
                style = MaterialTheme.typography.bodyLarge,
                color = TiffinOnSurface
            )
            Text(
                text = "Starting $recurringStart",
                style = MaterialTheme.typography.bodyMedium,
                color = TiffinMuted,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(Modifier.size(24.dp))
            Button(
                onClick = onPurchase,
                enabled = !isPurchasing,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(9.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TiffinPrimary)
            ) {
                Text(
                    text = if (isPurchasing) "Processing…" else "Start ₹1 trial",
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
private fun BenefitRow(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "✓",
            color = TiffinPrimary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
}

private fun formatTwentyFourHoursFromNow(): String {
    val date = Calendar.getInstance().apply {
        add(Calendar.HOUR_OF_DAY, 24)
    }.time
    return SimpleDateFormat(
        "EEEE, MMMM d 'at' h:mm a",
        Locale.getDefault()
    ).format(date)
}
