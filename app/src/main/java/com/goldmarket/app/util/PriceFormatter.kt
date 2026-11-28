package com.goldmarket.app.util

import java.text.NumberFormat
import java.util.Locale

object PriceFormatter {

    fun format(price: Long): String {
        val formatter = NumberFormat.getNumberInstance(Locale("fa", "IR"))
        return formatter.format(price)
    }

    fun formatWithToman(price: Long): String {
        return "${format(price)} تومان"
    }
}
