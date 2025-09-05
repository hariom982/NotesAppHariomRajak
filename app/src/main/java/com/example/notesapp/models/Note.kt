package com.example.notesapp.models

import android.net.Uri
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.util.UUID

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val content: String,
    val createdAt: String = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).toString(),
    val category: String = "Uncategorized"
)
data class NoteImage(
    val id: String = UUID.randomUUID().toString(),
    val uri: Uri,
    val caption: String = ""
)