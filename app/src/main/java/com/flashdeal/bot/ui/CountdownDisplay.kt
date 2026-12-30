package com.flashdeal.bot.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.flashdeal.bot.domain.CountdownEngine
import com.flashdeal.bot.domain.SynchronizedClock
import kotlinx.coroutines.delay

@Composable
fun CountdownDisplay(startAtMillis: Long, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val countdown = produceState(
        initialValue = CountdownEngine.calculate(startAtMillis, SynchronizedClock.nowMillis(context)),
        key1 = startAtMillis
    ) {
        while (true) {
            value = CountdownEngine.calculate(startAtMillis, SynchronizedClock.nowMillis(context))
            delay(1_000L)
        }
    }.value

    val message = if (countdown.isStarted) "Waktu promo tiba" else buildString {
        append("Mulai dalam ")
        if (countdown.days > 0) append("${countdown.days}h ")
        append("${countdown.hours.toString().padStart(2, '0')}:")
        append("${countdown.minutes.toString().padStart(2, '0')}:")
        append(countdown.seconds.toString().padStart(2, '0'))
    }
    Text(
        text = message,
        modifier = modifier,
        color = if (countdown.isStarted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
        style = MaterialTheme.typography.labelLarge
    )
}
