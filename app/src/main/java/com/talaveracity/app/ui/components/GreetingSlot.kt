package com.talaveracity.app.ui.components

import androidx.annotation.StringRes
import com.talaveracity.app.R

/**
 * Franjas horarias del día usadas en cabeceras contextuales de Tuverah.
 */
enum class GreetingSlot(
    @param:StringRes val greetingRes: Int,
    val emoji: String
) {
    MORNING(greetingRes = R.string.greeting_morning, emoji = "☀️"),
    AFTERNOON(greetingRes = R.string.greeting_afternoon, emoji = "🌤️"),
    NIGHT(greetingRes = R.string.greeting_night, emoji = "🌙")
}

/**
 * Calcula la franja de saludo de forma determinista a partir de la hora local (0..23):
 * - 06:00 a 12:59 -> MORNING
 * - 13:00 a 20:59 -> AFTERNOON
 * - 21:00 a 05:59 -> NIGHT
 */
fun resolveGreetingSlot(hourOfDay: Int): GreetingSlot {
    val normalizedHour = Math.floorMod(hourOfDay, 24)
    return when (normalizedHour) {
        in 6..12 -> GreetingSlot.MORNING
        in 13..20 -> GreetingSlot.AFTERNOON
        else -> GreetingSlot.NIGHT
    }
}
