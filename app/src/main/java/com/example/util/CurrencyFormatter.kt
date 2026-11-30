package com.example.util

import com.example.data.model.CashyCategories
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CurrencyFormatter {
    fun symbolFor(currencyCode: String): String {
        return CashyCategories.currencies.firstOrNull { it.first == currencyCode }?.second ?: "$"
    }

    fun format(amount: Double, currencyCode: String, withSpaceAfterSymbol: Boolean = false): String {
        val symbol = symbolFor(currencyCode)
        val nf = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        val sign = if (amount < 0) "-" else ""
        val absFormatted = nf.format(kotlin.math.abs(amount))
        return if (withSpaceAfterSymbol) "$sign$symbol $absFormatted" else "$sign$symbol$absFormatted"
    }

    fun formatShort(amount: Double, currencyCode: String): String {
        val symbol = symbolFor(currencyCode)
        val nf = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 0
        }
        return "$symbol${nf.format(amount)}"
    }

    fun formatDate(millis: Long, pattern: String = "dd/MM/yyyy"): String {
        return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(millis))
    }

    fun formatDayHeader(millis: Long): String {
        val fmt = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        val today = fmt.format(Date())
        val target = fmt.format(Date(millis))
        val yesterday = fmt.format(Date(System.currentTimeMillis() - 86400_000L))
        return when (target) {
            today -> "Today"
            yesterday -> "Yesterday"
            else -> SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(millis))
        }
    }
}
