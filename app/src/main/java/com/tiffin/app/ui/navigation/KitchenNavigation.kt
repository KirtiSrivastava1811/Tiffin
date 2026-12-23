package com.tiffin.app.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tiffin.app.analytics.Analytics
import com.tiffin.app.analytics.LogcatAnalytics
import com.tiffin.app.ui.screens.KitchenDetailScreen
import com.tiffin.app.ui.screens.KitchenListScreen
import com.tiffin.app.ui.screens.KitchenNotFoundScreen
import com.tiffin.app.ui.screens.PaywallScreen
import com.tiffin.app.ui.viewmodel.KitchensViewModel
import com.tiffin.app.ui.viewmodel.SubscriptionUiState
import com.tiffin.app.ui.viewmodel.SubscriptionViewModel

private object KitchenRoutes {
    const val LIST = "kitchens"
    const val DETAIL = "kitchen/{kitchenId}"
    const val PAYWALL = "paywall"
}

@Composable
fun TiffinNavHost(
    kitchensViewModel: KitchensViewModel = viewModel(),
    subscriptionViewModel: SubscriptionViewModel = viewModel()
) {
    val navController = rememberNavController()
    val analytics: Analytics = remember { LogcatAnalytics() }
    val kitchenUiState by kitchensViewModel.uiState.collectAsStateWithLifecycle()
    val selectedKitchenId by kitchensViewModel.selectedKitchenId.collectAsStateWithLifecycle()
    val subscriptionUiState by subscriptionViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(subscriptionUiState) {
        val readyState = subscriptionUiState as? SubscriptionUiState.Ready ?: return@LaunchedEffect
        if (
            !readyState.snapshot.isPaid &&
            readyState.snapshot.coldLaunchCount == 3 &&
            navController.currentDestination?.route != KitchenRoutes.PAYWALL
        ) {
            navController.navigate(KitchenRoutes.PAYWALL)
        }
    }

    NavHost(
        navController = navController,
        startDestination = KitchenRoutes.LIST
    ) {
        composable(KitchenRoutes.LIST) {
            KitchenListScreen(
                uiState = kitchenUiState,
                onRetry = kitchensViewModel::loadKitchens,
                onKitchenSelected = { kitchen ->
                    kitchensViewModel.selectKitchen(kitchen.id)
                    navController.navigate(detailRoute(kitchen.id))
                },
                analytics = analytics
            )
        }

        composable(
            route = KitchenRoutes.DETAIL,
            arguments = listOf(
                navArgument("kitchenId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val kitchenId = backStackEntry.arguments?.getString("kitchenId")
            LaunchedEffect(kitchenId) {
                kitchenId?.let(kitchensViewModel::selectKitchen)
            }

            val kitchen = kitchensViewModel.kitchenById(kitchenId)
            val isSubscribed = (subscriptionUiState as? SubscriptionUiState.Ready)
                ?.snapshot
                ?.isPaid == true

            if (kitchen == null) {
                KitchenNotFoundScreen(
                    onBack = { navController.popBackStack() }
                )
            } else {
                KitchenDetailScreen(
                    kitchen = kitchen,
                    isSubscribed = isSubscribed,
                    onBack = { navController.popBackStack() },
                    analytics = analytics,
                    onSubscribe = {
                        if (!isSubscribed) {
                            navController.navigate(KitchenRoutes.PAYWALL)
                        }
                    }
                )
            }
        }

        composable(KitchenRoutes.PAYWALL) {
            when (val state = subscriptionUiState) {
                SubscriptionUiState.Loading -> LoadingPaywallState()
                is SubscriptionUiState.Error -> KitchenNotFoundScreen(
                    onBack = { navController.popBackStack() }
                )

                is SubscriptionUiState.Ready -> {
                    val kitchen = kitchensViewModel.kitchenById(selectedKitchenId)
                    if (state.snapshot.isPaid) {
                        LaunchedEffect(state.snapshot.purchaseTimestamp) {
                            navController.popBackStack()
                        }
                    } else {
                        PaywallScreen(
                            kitchenName = kitchen?.name,
                            isPurchasing = state.isPurchasing,
                            onBack = { navController.popBackStack() },
                            onPurchase = subscriptionViewModel::purchase,
                            analytics = analytics
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingPaywallState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
    }
}

private fun detailRoute(kitchenId: String): String = "kitchen/$kitchenId"
