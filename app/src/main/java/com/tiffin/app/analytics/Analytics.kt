package com.tiffin.app.analytics

import android.util.Log

interface Analytics {
    fun trackKitchenListViewed()
    fun trackKitchenDetailViewed(kitchenId: String)
    fun trackPaywallViewed()
    fun trackTrialPurchased()
}

class LogcatAnalytics : Analytics {
    override fun trackKitchenListViewed() {
        log(KITCHEN_LIST_VIEWED)
    }

    override fun trackKitchenDetailViewed(kitchenId: String) {
        log("$KITCHEN_DETAIL_VIEWED kitchenId=$kitchenId")
    }

    override fun trackPaywallViewed() {
        log(PAYWALL_VIEWED)
    }

    override fun trackTrialPurchased() {
        log(TRIAL_PURCHASED)
    }

    private fun log(event: String) {
        Log.d(TAG, event)
    }

    private companion object {
        const val TAG = "TiffinAnalytics"
        const val KITCHEN_LIST_VIEWED = "kitchen_list_viewed"
        const val KITCHEN_DETAIL_VIEWED = "kitchen_detail_viewed"
        const val PAYWALL_VIEWED = "paywall_viewed"
        const val TRIAL_PURCHASED = "trial_purchased"
    }
}
