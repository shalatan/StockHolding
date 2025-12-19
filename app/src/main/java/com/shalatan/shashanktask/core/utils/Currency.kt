package com.shalatan.shashanktask.core.utils

import java.text.NumberFormat
import java.util.*

fun Double.toIndianCurrencyFormat(): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    formatter.maximumFractionDigits = 2
    formatter.minimumFractionDigits = 2
    formatter.currency = Currency.getInstance("INR")
    return formatter.format(this.coerceAtLeast(0.0)) // Always format positive first
}

fun Double.formattedIndianRupee(
    includeSymbol: Boolean = true,
    includePlusMinus: Boolean = true
): String {
    val absValue = kotlin.math.abs(this)
    val formatted = absValue.toIndianCurrencyFormat()

    if (!includeSymbol) {
        // Remove ₹ and space
        val withoutSymbol = formatted.replace("₹", "").trim()
        return if (includePlusMinus) {
            when {
                this > 0 -> "+ $withoutSymbol"
                this < 0 -> "- $withoutSymbol"
                else -> withoutSymbol
            }
        } else withoutSymbol
    }

    return when {
        this > 0 && includePlusMinus -> formatted.replace("₹", "+ ₹")
        this < 0 -> formatted.replace("₹", "-₹")
        else -> formatted
    }
}