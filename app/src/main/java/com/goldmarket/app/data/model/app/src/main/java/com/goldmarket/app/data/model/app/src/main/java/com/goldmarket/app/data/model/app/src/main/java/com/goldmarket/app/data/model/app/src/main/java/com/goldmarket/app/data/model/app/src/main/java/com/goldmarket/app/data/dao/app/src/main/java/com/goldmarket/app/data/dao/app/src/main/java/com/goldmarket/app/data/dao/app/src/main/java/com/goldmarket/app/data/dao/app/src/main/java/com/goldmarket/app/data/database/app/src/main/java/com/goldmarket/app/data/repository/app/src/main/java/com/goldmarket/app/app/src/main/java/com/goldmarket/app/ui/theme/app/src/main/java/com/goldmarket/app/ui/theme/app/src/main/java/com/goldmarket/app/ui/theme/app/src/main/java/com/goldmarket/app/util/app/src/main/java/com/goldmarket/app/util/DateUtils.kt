package com.goldmarket.app.util

import saman.zamani.persiandate.PersianDate
import saman.zamani.persiandate.PersianDateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class DateType {
    SHAMSI, QAMARI, MILADI
}

object DateUtils {

    fun format(timestamp: Long, type: DateType = DateType.SHAMSI): String {
        return when (type) {
            DateType.SHAMSI -> {
                val persianDate = PersianDate(timestamp)
                val formatter = PersianDateFormat("Y/m/d H:i")
                formatter.format(persianDate)
            }
            DateType.MILADI -> {
                val sdf = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US)
                sdf.format(Date(timestamp))
            }
            DateType.QAMARI -> {
                // تقریبی (برای نسخه کامل می‌تونیم کتابخانه دقیق‌تر اضافه کنیم)
                val persianDate = PersianDate(timestamp)
                val formatter = PersianDateFormat("Y/m/d H:i")
                "قمری ≈ ${formatter.format(persianDate)}"
            }
        }
    }
}
