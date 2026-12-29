package com.flashdeal.bot.online

data class OnlinePromo(
    val id: String,
    val title: String,
    val store: String,
    val price: String,
    val productUrl: String,
    val startAtMillis: Long
)
