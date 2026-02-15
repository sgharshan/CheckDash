package com.example.shopapp.data

import android.content.Context
import org.json.JSONObject
import java.io.File

data class AppSettings(
    val shopName: String = "My Shop",
    val cardPrices: Map<Int, Int> = getDefaultPrices(),
    val passcode: String? = null
)

fun getDefaultPrices(): Map<Int, Int> {
    val map = mutableMapOf<Int, Int>()
    (1..8).forEach { map[it] = 5 }
    (9..13).forEach { map[it] = 3 }
    (14..18).forEach { map[it] = 2 }
    (19..20).forEach { map[it] = 1 }
    return map
}

class SettingsRepository(private val context: Context) {
    private val fileName = "app_settings.json"

    fun saveSettings(settings: AppSettings) {
        try {
            val json = JSONObject()
            json.put("shopName", settings.shopName)
            if (settings.passcode != null) {
                json.put("passcode", settings.passcode)
            }
            
            val pricesJson = JSONObject()
            settings.cardPrices.forEach { (k, v) ->
                pricesJson.put(k.toString(), v)
            }
            json.put("cardPrices", pricesJson)

            val file = File(context.filesDir, fileName)
            file.writeText(json.toString(2))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun loadSettings(): AppSettings {
        val file = File(context.filesDir, fileName)
        if (!file.exists()) return AppSettings()

        return try {
            val json = JSONObject(file.readText())
            val shopName = json.optString("shopName", "My Shop")
            val passcode = if (json.has("passcode")) json.getString("passcode") else null
            
            val pricesJson = json.optJSONObject("cardPrices")
            val prices = mutableMapOf<Int, Int>()
            if (pricesJson != null) {
                for (key in pricesJson.keys()) {
                    prices[key.toInt()] = pricesJson.getInt(key)
                }
            } else {
                prices.putAll(getDefaultPrices())
            }

            AppSettings(shopName, prices, passcode)
        } catch (e: Exception) {
            AppSettings()
        }
    }
}
