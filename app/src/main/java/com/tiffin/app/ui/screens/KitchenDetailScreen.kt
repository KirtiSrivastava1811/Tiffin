package com.tiffin.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tiffin.app.analytics.Analytics
import com.tiffin.app.data.model.Kitchen
import com.tiffin.app.data.model.KitchenType
import com.tiffin.app.ui.theme.TiffinDivider
import com.tiffin.app.ui.theme.TiffinMuted
import com.tiffin.app.ui.theme.TiffinPaleLime
import com.tiffin.app.ui.theme.TiffinPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KitchenDetailScreen(
    kitchen: Kitchen,
    isSubscribed: Boolean,
    onBack: () -> Unit,
    onSubscribe: () -> Unit,
    analytics: Analytics
) {
    LaunchedEffect(kitchen.id) {
        analytics.trackKitchenDetailViewed(kitchen.id)
    }

    val menu = listOf(
        "Mon" to kitchen.weeklyMenu.monday,
        "Tue" to kitchen.weeklyMenu.tuesday,
        "Wed" to kitchen.weeklyMenu.wednesday,
        "Thu" to kitchen.weeklyMenu.thursday,
        "Fri" to kitchen.weeklyMenu.friday,
        "Sat" to kitchen.weeklyMenu.saturday,
        "Sun" to kitchen.weeklyMenu.sunday
    )

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 24.dp,
                top = 12.dp,
                end = 24.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                TextButton(
                    onClick = onBack,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "‹ Kitchen details",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(TiffinPaleLime),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🍱", style = MaterialTheme.typography.headlineLarge)
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = kitchen.name,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "₹${kitchen.pricePerTiffin} / tiffin · ${"%.1f".format(kitchen.rating)} · ${if (kitchen.type == KitchenType.VEG) "Veg" else "Non-veg"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            item {
                Text(
                    text = "Weekly menu",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(
                items = menu,
                key = { (day, _) -> day }
            ) { (day, meal) ->
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = day,
                            modifier = Modifier.weight(0.22f),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = meal,
                            modifier = Modifier.weight(0.78f),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TiffinMuted
                        )
                    }
                    HorizontalDivider(color = TiffinDivider)
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
                if (isSubscribed) {
                    Text(
                        text = "Subscribed",
                        color = TiffinPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    Button(
                        onClick = onSubscribe,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(9.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TiffinPrimary
                        )
                    ) {
                        Text("Subscribe", color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
        }
    }
}

@Composable
fun KitchenNotFoundScreen(
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Kitchen unavailable",
            style = MaterialTheme.typography.headlineSmall
        )
        TextButton(onClick = onBack) {
            Text("Back to kitchens")
        }
    }
}
