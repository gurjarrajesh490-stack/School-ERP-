package com.example.core

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/**
 * Formats an integer/long rupee amount using the Indian numbering system:
 * e.g. 5534760 -> "₹55,34,760", 124500 -> "₹1,24,500", 850 -> "₹850"
 */
fun formatInr(amount: Long): String {
    val negative = amount < 0
    val digits = abs(amount).toString()
    val formatted = if (digits.length <= 3) {
        digits
    } else {
        val lastThree = digits.takeLast(3)
        val remaining = digits.dropLast(3)
        val grouped = remaining.reversed().chunked(2).joinToString(",").reversed()
        "$grouped,$lastThree"
    }
    return if (negative) "-₹$formatted" else "₹$formatted"
}

fun formatInr(amount: Int): String = formatInr(amount.toLong())

fun calculateCbseGrade(marks: Int, maxMarks: Int = 100): String {
    val pct = if (maxMarks <= 0) 0 else (marks * 100) / maxMarks
    return when {
        pct >= 91 -> "A1"
        pct >= 81 -> "A2"
        pct >= 71 -> "B1"
        pct >= 61 -> "B2"
        pct >= 51 -> "C1"
        pct >= 41 -> "C2"
        pct >= 33 -> "D"
        else -> "E"
    }
}

fun calculateCbseGradePoint(grade: String): Double = when (grade) {
    "A1" -> 10.0
    "A2" -> 9.0
    "B1" -> 8.0
    "B2" -> 7.0
    "C1" -> 6.0
    "C2" -> 5.0
    "D" -> 4.0
    else -> 0.0
}

fun currentTimeLabel(): String =
    SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(Date())

fun currentDateIso(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date())

fun currentDatePretty(): String =
    SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date())

fun currentGreeting(): String {
    val hour = SimpleDateFormat("HH", Locale.ENGLISH).format(Date()).toIntOrNull() ?: 12
    return when {
        hour < 12 -> "Good Morning"
        hour < 17 -> "Good Afternoon"
        else -> "Good Evening"
    }
}
