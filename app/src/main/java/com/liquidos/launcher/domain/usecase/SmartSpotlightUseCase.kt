package com.liquidos.launcher.domain.usecase

import java.util.Locale
import kotlin.math.roundToInt

sealed interface SpotlightInstantResult {
    data class Calculation(val expression: String, val result: String) : SpotlightInstantResult
    data class UnitConversion(val query: String, val result: String) : SpotlightInstantResult
    data class QuickToggle(val actionKey: String, val title: String, val subtitle: String) : SpotlightInstantResult
}

/**
 * Pure offline parser for Smart Spotlight: instant calculator, unit converter, and system toggles.
 */
object SmartSpotlightUseCase {

    private val mathRegex = Regex("""^\s*(-?\d+(?:\.\d+)?)\s*([+\-*/x×])\s*(-?\d+(?:\.\d+)?)\s*$""")
    private val convertRegex = Regex("""^\s*(-?\d+(?:\.\d+)?)\s*(cm|ft|kg|lbs|c|f)\s+(?:to|ke)\s+(cm|ft|kg|lbs|c|f)\s*$""", RegexOption.IGNORE_CASE)

    fun evaluate(rawQuery: String): SpotlightInstantResult? {
        val q = rawQuery.trim()
        if (q.isEmpty()) return null

        parseToggle(q.lowercase(Locale.ROOT))?.let { return it }
        parseMath(q)?.let { return it }
        parseConversion(q)?.let { return it }
        return null
    }

    private fun parseToggle(lower: String): SpotlightInstantResult.QuickToggle? = when (lower) {
        "wifi", "wi-fi" -> SpotlightInstantResult.QuickToggle("wifi", "Wi-Fi", "Buka pengaturan / toggle Wi-Fi")
        "senter", "flashlight", "torch" -> SpotlightInstantResult.QuickToggle("senter", "Senter", "Nyalakan atau matikan lampu flash")
        "standby" -> SpotlightInstantResult.QuickToggle("standby", "StandBy Mode", "Aktifkan jam meja lanskap")
        else -> null
    }

    private fun parseMath(query: String): SpotlightInstantResult.Calculation? {
        val match = mathRegex.matchEntire(query) ?: return null
        val a = match.groupValues[1].toDoubleOrNull() ?: return null
        val op = match.groupValues[2]
        val b = match.groupValues[3].toDoubleOrNull() ?: return null

        val value = when (op) {
            "+" -> a + b
            "-" -> a - b
            "*", "x", "×" -> a * b
            "/" -> if (b == 0.0) return null else a / b
            else -> return null
        }

        val formatted = if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", value)
        }
        return SpotlightInstantResult.Calculation(query, formatted)
    }

    private fun parseConversion(query: String): SpotlightInstantResult.UnitConversion? {
        val match = convertRegex.matchEntire(query) ?: return null
        val value = match.groupValues[1].toDoubleOrNull() ?: return null
        val from = match.groupValues[2].lowercase(Locale.ROOT)
        val to = match.groupValues[3].lowercase(Locale.ROOT)

        val converted = when (from to to) {
            "cm" to "ft" -> String.format(Locale.US, "%.2f ft", value / 30.48)
            "ft" to "cm" -> String.format(Locale.US, "%.2f cm", value * 30.48)
            "kg" to "lbs" -> String.format(Locale.US, "%.2f lbs", value * 2.20462)
            "lbs" to "kg" -> String.format(Locale.US, "%.2f kg", value / 2.20462)
            "c" to "f" -> String.format(Locale.US, "%.1f °F", (value * 9.0 / 5.0) + 32.0)
            "f" to "c" -> String.format(Locale.US, "%.1f °C", (value - 32.0) * 5.0 / 9.0)
            else -> return null
        }
        return SpotlightInstantResult.UnitConversion(query, converted)
    }
}
