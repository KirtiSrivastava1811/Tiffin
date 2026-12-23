package com.tiffin.app.data.repository

import android.content.res.AssetManager
import com.tiffin.app.data.model.Kitchen
import com.tiffin.app.data.model.KitchenType
import com.tiffin.app.data.model.WeeklyMenu
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

class KitchenRepository(
    private val assetManager: AssetManager
) {
    suspend fun loadKitchens(): List<Kitchen> = withContext(Dispatchers.IO) {
        val json = assetManager.open(ASSET_FILE_NAME).bufferedReader().use { it.readText() }
        parseKitchens(json)
    }

    private fun parseKitchens(json: String): List<Kitchen> {
        val kitchens = JSONArray(json)

        return buildList(kitchens.length()) {
            for (index in 0 until kitchens.length()) {
                val kitchen = kitchens.getJSONObject(index)
                val menu = kitchen.getJSONObject("weeklyMenu")

                add(
                    Kitchen(
                        id = kitchen.getString("id"),
                        name = kitchen.getString("name"),
                        cuisine = kitchen.getString("cuisine"),
                        pricePerTiffin = kitchen.getInt("pricePerTiffin"),
                        type = KitchenType.valueOf(kitchen.getString("type")),
                        rating = kitchen.getDouble("rating"),
                        weeklyMenu = WeeklyMenu(
                            monday = menu.getString("monday"),
                            tuesday = menu.getString("tuesday"),
                            wednesday = menu.getString("wednesday"),
                            thursday = menu.getString("thursday"),
                            friday = menu.getString("friday"),
                            saturday = menu.getString("saturday"),
                            sunday = menu.getString("sunday")
                        )
                    )
                )
            }
        }
    }

    private companion object {
        const val ASSET_FILE_NAME = "kitchens.json"
    }
}
