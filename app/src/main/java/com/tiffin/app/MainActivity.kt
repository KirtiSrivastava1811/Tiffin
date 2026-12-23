package com.tiffin.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import com.tiffin.app.ui.navigation.TiffinNavHost
import com.tiffin.app.ui.theme.TiffinTheme
import com.tiffin.app.ui.viewmodel.SubscriptionViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val subscriptionViewModel =
            ViewModelProvider(this)[SubscriptionViewModel::class.java]
        subscriptionViewModel.initialize(countColdLaunch = savedInstanceState == null)

        setContent {
            TiffinTheme {
                TiffinNavHost(subscriptionViewModel = subscriptionViewModel)
            }
        }
    }
}
