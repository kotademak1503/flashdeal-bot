package com.flashdeal.bot.online

import android.content.Context

class PromoFeedSettings(context: Context) {
    private val preferences = context.getSharedPreferences("promo_feed_settings", Context.MODE_PRIVATE)

    fun endpoint(): String = preferences.getString(KEY_ENDPOINT, "").orEmpty()

    fun saveEndpoint(value: String) {
        preferences.edit().putString(KEY_ENDPOINT, value.trim()).apply()
    }

    companion object {
        private const val KEY_ENDPOINT = "public_json_feed_endpoint"
    }
}
