package com.example.core

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/**
 * Zero-permission Android intent helpers for sharing receipts/reports/reminders
 * (WhatsApp, SMS, Email) and dialing parent/driver contacts safely.
 */
fun sharePlainText(context: Context, subject: String, body: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    val chooser = Intent.createChooser(sendIntent, subject)
    try {
        context.startActivity(chooser)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "No app available to share this text.", Toast.LENGTH_SHORT).show()
    }
}

fun dialPhoneNumber(context: Context, rawPhone: String) {
    val cleaned = rawPhone.filter { it.isDigit() || it == '+' }
    if (cleaned.isBlank()) {
        Toast.makeText(context, "Phone number is not available.", Toast.LENGTH_SHORT).show()
        return
    }
    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned"))
    try {
        context.startActivity(dialIntent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "No dialer app found on this device.", Toast.LENGTH_SHORT).show()
    }
}
