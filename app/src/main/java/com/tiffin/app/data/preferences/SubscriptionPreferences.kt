package com.tiffin.app.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

data class SubscriptionSnapshot(
    val isPaid: Boolean,
    val purchaseTimestamp: Long?,
    val coldLaunchCount: Int
)

data class PurchaseResult(
    val snapshot: SubscriptionSnapshot,
    val purchasedNow: Boolean
)

private val Context.subscriptionDataStore by preferencesDataStore(
    name = "subscription_preferences"
)

class SubscriptionRepository(
    context: Context
) {
    private val dataStore = context.applicationContext.subscriptionDataStore

    suspend fun readSnapshot(): SubscriptionSnapshot =
        dataStore.data.first().toSnapshot()

    suspend fun recordColdLaunch(): SubscriptionSnapshot {
        val updatedPreferences = dataStore.edit { preferences ->
            if (preferences[IS_PAID_KEY] != true) {
                val currentCount = preferences[COLD_LAUNCH_COUNT_KEY] ?: 0
                preferences[COLD_LAUNCH_COUNT_KEY] = currentCount + 1
            }
        }
        return updatedPreferences.toSnapshot()
    }

    suspend fun purchase(): PurchaseResult {
        var purchasedNow = false
        val updatedPreferences = dataStore.edit { preferences ->
            if (preferences[IS_PAID_KEY] != true) {
                preferences[IS_PAID_KEY] = true
                preferences[PURCHASE_TIMESTAMP_KEY] = System.currentTimeMillis()
                purchasedNow = true
            }
        }
        return PurchaseResult(
            snapshot = updatedPreferences.toSnapshot(),
            purchasedNow = purchasedNow
        )
    }

    private fun androidx.datastore.preferences.core.Preferences.toSnapshot(): SubscriptionSnapshot {
        return SubscriptionSnapshot(
            isPaid = this[IS_PAID_KEY] ?: false,
            purchaseTimestamp = this[PURCHASE_TIMESTAMP_KEY],
            coldLaunchCount = this[COLD_LAUNCH_COUNT_KEY] ?: 0
        )
    }

    private companion object {
        val IS_PAID_KEY = booleanPreferencesKey("is_paid")
        val PURCHASE_TIMESTAMP_KEY = longPreferencesKey("purchase_timestamp")
        val COLD_LAUNCH_COUNT_KEY = intPreferencesKey("cold_launch_count")
    }
}
