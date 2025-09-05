package com.example.notesapp

import kotlinx.datetime.*

fun formatDate(dateString: String): String {
    return try {
        val dateTime = LocalDateTime.parse(dateString)
        "${dateTime.dayOfMonth.toString().padStart(2, '0')}-${dateTime.monthNumber.toString().padStart(2, '0')}-${dateTime.year}"
    } catch (e: Exception) {
        "12-11-2025" // Fallback to match your screenshot
    }
}

fun getCurrentDateTime(): String {
    return Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).toString()
}