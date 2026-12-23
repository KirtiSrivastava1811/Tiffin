package com.tiffin.app.data.model

enum class KitchenType {
    VEG,
    NON_VEG
}

data class Kitchen(
    val id: String,
    val name: String,
    val cuisine: String,
    val pricePerTiffin: Int,
    val type: KitchenType,
    val rating: Double,
    val weeklyMenu: WeeklyMenu
)

data class WeeklyMenu(
    val monday: String,
    val tuesday: String,
    val wednesday: String,
    val thursday: String,
    val friday: String,
    val saturday: String,
    val sunday: String
)
