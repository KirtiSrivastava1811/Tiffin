package com.tiffin.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tiffin.app.analytics.Analytics
import com.tiffin.app.data.model.Kitchen
import com.tiffin.app.data.model.KitchenType
import com.tiffin.app.ui.theme.TiffinDivider
import com.tiffin.app.ui.theme.TiffinMuted
import com.tiffin.app.ui.theme.TiffinPaleGreen
import com.tiffin.app.ui.theme.TiffinPalePeach
import com.tiffin.app.ui.theme.TiffinSurface
import com.tiffin.app.ui.viewmodel.KitchensUiState

@Composable
fun KitchenListScreen(
    uiState: KitchensUiState,
    onRetry: () -> Unit,
    onKitchenSelected: (Kitchen) -> Unit,
    analytics: Analytics
) {
    LaunchedEffect(Unit) {
        analytics.trackKitchenListViewed()
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        when (uiState) {
            KitchensUiState.Loading -> LoadingState(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )

            KitchensUiState.Empty -> EmptyState(
                onRetry = onRetry,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )

            is KitchensUiState.Error -> ErrorState(
                message = uiState.message,
                onRetry = onRetry,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )

            is KitchensUiState.Success -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = 24.dp,
                    top = 18.dp,
                    end = 24.dp,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Column {
                        Text(
                            text = "Tiffin.",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Fresh food, close to home",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TiffinMuted
                        )
                        Spacer(Modifier.height(18.dp))
                        Surface(
                            color = TiffinPaleGreen,
                            shape = RoundedCornerShape(11.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "⌕  Explore kitchens",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(
                                    horizontal = 14.dp,
                                    vertical = 11.dp
                                )
                            )
                        }
                        Spacer(Modifier.height(22.dp))
                        Text(
                            text = "Kitchens near you",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }

                items(
                    items = uiState.kitchens,
                    key = { kitchen -> kitchen.id }
                ) { kitchen ->
                    KitchenCard(
                        kitchen = kitchen,
                        onClick = { onKitchenSelected(kitchen) }
                    )
                }
            }
        }
    }
}

@Composable
private fun KitchenCard(
    kitchen: Kitchen,
    onClick: () -> Unit
) {
    val badgeColor = if (kitchen.id.hashCode() % 2 == 0) {
        TiffinPaleGreen
    } else {
        TiffinPalePeach
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(11.dp),
        colors = CardDefaults.cardColors(containerColor = TiffinSurface),
        border = BorderStroke(1.dp, TiffinDivider)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🍱", style = MaterialTheme.typography.titleLarge)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = kitchen.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${kitchen.cuisine} · ${kitchen.type.toDisplayName()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TiffinMuted
                )
                Text(
                    text = "₹${kitchen.pricePerTiffin} · ★ ${"%.1f".format(kitchen.rating)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private fun KitchenType.toDisplayName(): String =
    if (this == KitchenType.VEG) "Veg" else "Non-veg"

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            modifier = Modifier.semantics {
                contentDescription = "Loading kitchens"
            }
        )
    }
}

@Composable
private fun EmptyState(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    MessageState(
        title = "No kitchens available",
        message = "There are no home kitchens to show right now.",
        buttonLabel = "Try again",
        onButtonClick = onRetry,
        modifier = modifier
    )
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    MessageState(
        title = "Could not load kitchens",
        message = message,
        buttonLabel = "Retry",
        onButtonClick = onRetry,
        modifier = modifier
    )
}

@Composable
private fun MessageState(
    title: String,
    message: String,
    buttonLabel: String,
    onButtonClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = TiffinMuted
        )
        Button(onClick = onButtonClick) {
            Text(buttonLabel)
        }
    }
}
