package com.example.notesapp

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.notesapp.models.NoteImage
import com.example.notesapp.viewModel.NotesViewModel
import com.example.notesapp.viewModel.ThemeViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteDetailScreen(
    viewModel: NotesViewModel,
    themeViewModel: ThemeViewModel,
    noteId: Int,
    onNavigateBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val currentNote by viewModel.currentNote.collectAsState()

    var title by remember { mutableStateOf(TextFieldValue("")) }
    var content by remember { mutableStateOf(AnnotatedString("")) }
    var contentSelection by remember { mutableStateOf(TextRange.Zero) }
    var showMenu by remember { mutableStateOf(false) }
    var showCategoryMenu by remember { mutableStateOf(false) }
    var dropdowntext by remember { mutableStateOf("Uncategorized") }

    // New text styling states
    var activeFormats by remember { mutableStateOf(setOf<String>()) }
    var currentTextStyle by remember { mutableStateOf(SpanStyle()) }

    // Dialog states
    var showFormattingDialog by remember { mutableStateOf(false) }
    var showEmojiPicker by remember { mutableStateOf(false) }
    var showVoiceNoteDialog by remember { mutableStateOf(false) }
    var showCameraOptions by remember { mutableStateOf(false) }
    var showChartDialog by remember { mutableStateOf(false) }
    var showSyncDialog by remember { mutableStateOf(false) }

    // Recording and syncing states
    var isRecording by remember { mutableStateOf(false) }
    var recordingTime by remember { mutableStateOf(0) }
    var isSyncing by remember { mutableStateOf(false) }
    var syncProgress by remember { mutableStateOf(0f) }
    // Image gallery state
    var noteImages by remember(noteId) { mutableStateOf(emptyList<NoteImage>()) }
    var showImageDialog by remember { mutableStateOf(false) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    // History for undo/redo
    var titleHistory by remember { mutableStateOf(listOf(TextFieldValue(""))) }
    var contentHistory by remember { mutableStateOf(listOf(AnnotatedString(""))) }
    var historyIndex by remember { mutableStateOf(0) }

    val currentTheme by themeViewModel.currentTheme

    // Load note when screen opens - FIXED VERSION
    LaunchedEffect(noteId) {
        if (noteId != 0) {
            // Load existing note
            viewModel.loadNote(noteId)
        } else {
            // Clear current note for new note creation
            viewModel.clearCurrentNote()
        }
    }

    // Update UI when note loads - FIXED VERSION
    LaunchedEffect(noteId, currentNote) {
        if (noteId != 0 && currentNote != null) {
            // Only update UI for existing notes
            currentNote?.let { note ->
                title = TextFieldValue(note.title)
                content = AnnotatedString(note.content)
                titleHistory = listOf(TextFieldValue(note.title))
                contentHistory = listOf(AnnotatedString(note.content))
                historyIndex = 0
            }
        } else if (noteId == 0) {
            // Reset everything for new note
            title = TextFieldValue("")
            content = AnnotatedString("")
            contentSelection = TextRange.Zero
            titleHistory = listOf(TextFieldValue(""))
            contentHistory = listOf(AnnotatedString(""))
            historyIndex = 0
            dropdowntext = "Uncategorized"
            activeFormats = setOf()
            currentTextStyle = SpanStyle()
        }
    }

    // Recording timer
    LaunchedEffect(isRecording) {
        if (isRecording) {
            while (isRecording) {
                delay(1000)
                recordingTime++
            }
        } else {
            recordingTime = 0
        }
    }

    // Sync progress simulation
    LaunchedEffect(isSyncing) {
        if (isSyncing) {
            for (i in 0..100 step 10) {
                syncProgress = i / 100f
                delay(200)
            }
            isSyncing = false
            syncProgress = 0f
            Toast.makeText(context, "Sync completed!", Toast.LENGTH_SHORT).show()
        }
    }

    // Save note when navigating back
    DisposableEffect(Unit) {
        onDispose {
            if (title.text.isNotBlank() || content.text.isNotBlank()) {
                scope.launch {
                    viewModel.saveNote(title.text, content.text, noteId)
                }
            }
        }
    }

    // Helper function to update current text style based on active formats
    fun updateCurrentTextStyle() {
        var style = SpanStyle()

        if (activeFormats.contains("bold")) {
            style = style.copy(fontWeight = FontWeight.Bold)
        }
        if (activeFormats.contains("italic")) {
            style = style.copy(fontStyle = FontStyle.Italic)
        }
        if (activeFormats.contains("underline")) {
            style = style.copy(textDecoration = TextDecoration.Underline)
        }
        if (activeFormats.contains("strikethrough")) {
            style = style.copy(textDecoration = TextDecoration.LineThrough)
        }
        if (activeFormats.contains("code")) {
            style = style.copy(fontFamily = FontFamily.Monospace)
        }

        currentTextStyle = style
    }

    // Helper functions
    fun addToHistory(newTitle: TextFieldValue, newContent: AnnotatedString) {
        val newTitleHistory = titleHistory.take(historyIndex + 1) + newTitle
        val newContentHistory = contentHistory.take(historyIndex + 1) + newContent
        titleHistory = newTitleHistory
        contentHistory = newContentHistory
        historyIndex = newTitleHistory.size - 1
    }

    fun undo() {
        if (historyIndex > 0) {
            historyIndex--
            title = titleHistory[historyIndex]
            content = contentHistory[historyIndex]
        }
    }

    fun redo() {
        if (historyIndex < titleHistory.size - 1) {
            historyIndex++
            title = titleHistory[historyIndex]
            content = contentHistory[historyIndex]
        }
    }

    fun saveNote() {
        scope.launch {
            viewModel.saveNote(title.text, content.text, noteId)
            Toast.makeText(context, "Note saved successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareNote() {
        val shareText = if (title.text.isNotBlank()) {
            "${title.text}\n\n${content.text}"
        } else {
            content.text
        }

        if (shareText.isNotBlank()) {
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
                putExtra(Intent.EXTRA_SUBJECT, title.text.ifBlank { "Shared Note" })
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Note"))
        } else {
            Toast.makeText(context, "Nothing to share", Toast.LENGTH_SHORT).show()
        }
    }

    // Updated formatSelectedText function that also handles toggle mode
    fun formatSelectedText(format: String) {
        val selection = contentSelection

        // If no text is selected, toggle the format for future typing
        if (selection.start == selection.end) {
            if (activeFormats.contains(format)) {
                activeFormats = activeFormats - format
            } else {
                activeFormats = activeFormats + format
            }
            updateCurrentTextStyle()
            return
        }

        // Existing logic for selected text formatting...
        val builder = AnnotatedString.Builder()
        val beforeText = content.text.substring(0, selection.start)
        val selectedText = content.text.substring(selection.start, selection.end)
        val afterText = content.text.substring(selection.end)

        // Copy existing styles from the original content
        content.spanStyles.forEach { span ->
            if (span.end <= selection.start || span.start >= selection.end) {
                // Keep styles outside selection
                builder.addStyle(span.item, span.start, span.end)
            } else if (span.start < selection.start && span.end > selection.end) {
                // Style spans across selection - split it
                builder.addStyle(span.item, span.start, selection.start)
                builder.addStyle(span.item, selection.end, span.end)
            } else if (span.start < selection.start) {
                // Style starts before selection
                builder.addStyle(span.item, span.start, selection.start)
            } else if (span.end > selection.end) {
                // Style ends after selection
                builder.addStyle(span.item, selection.end, span.end)
            }
        }

        content.getStringAnnotations(0, content.text.length).forEach { annotation ->
            builder.addStringAnnotation(
                tag = annotation.tag,
                annotation = annotation.item,
                start = annotation.start,
                end = annotation.end
            )
        }

        // Add the original text
        builder.append(beforeText)

        when (format) {
            "bold" -> {
                builder.append(selectedText)
                builder.addStyle(
                    SpanStyle(fontWeight = FontWeight.Bold),
                    selection.start,
                    selection.start + selectedText.length
                )
            }
            "italic" -> {
                builder.append(selectedText)
                builder.addStyle(
                    SpanStyle(fontStyle = FontStyle.Italic),
                    selection.start,
                    selection.start + selectedText.length
                )
            }
            "underline" -> {
                builder.append(selectedText)
                builder.addStyle(
                    SpanStyle(textDecoration = TextDecoration.Underline),
                    selection.start,
                    selection.start + selectedText.length
                )
            }
            "strikethrough" -> {
                val newText = "~~$selectedText~~"
                builder.append(newText)
                builder.addStyle(
                    SpanStyle(textDecoration = TextDecoration.LineThrough),
                    selection.start,
                    selection.start + newText.length
                )
            }
            "code" -> {
                val newText = "`$selectedText`"
                builder.append(newText)
                builder.addStyle(
                    SpanStyle(fontFamily = FontFamily.Monospace),
                    selection.start,
                    selection.start + newText.length
                )
            }
            "quote" -> {
                val newText = "\n> $selectedText\n"
                builder.append(newText)
            }
            "bullet" -> {
                val newText = "\n• $selectedText\n"
                builder.append(newText)
            }
            "number" -> {
                val newText = "\n1. $selectedText\n"
                builder.append(newText)
            }
        }

        // Append the text after the selection
        builder.append(afterText)

        val newContent = builder.toAnnotatedString()
        addToHistory(title, newContent)
        content = newContent
        // Adjust selection to account for any text length changes
        val newSelectionEnd = when (format) {
            "strikethrough" -> selection.start + selectedText.length + 4 // Account for ~~
            "code" -> selection.start + selectedText.length + 2 // Account for ``
            "quote" -> selection.start + selectedText.length + 4 // Account for \n> and \n
            "bullet" -> selection.start + selectedText.length + 3 // Account for \n• and \n
            "number" -> selection.start + selectedText.length + 4 // Account for \n1. and \n
            else -> selection.end
        }
        contentSelection = TextRange(selection.start, newSelectionEnd)
    }

    // Enhanced insertTextAtCursor function that applies active formatting
    fun insertTextAtCursor(text: String) {
        val selection = contentSelection
        val builder = AnnotatedString.Builder()

        // Copy existing styles and annotations
        content.spanStyles.forEach { span ->
            builder.addStyle(span.item, span.start, span.end)
        }
        content.getStringAnnotations(0, content.text.length).forEach { annotation ->
            builder.addStringAnnotation(
                tag = annotation.tag,
                annotation = annotation.item,
                start = annotation.start,
                end = annotation.end
            )
        }

        // Insert text at cursor position
        val beforeText = content.text.substring(0, selection.start)
        val afterText = content.text.substring(selection.start)
        builder.append(beforeText)

        val insertStartIndex = selection.start
        builder.append(text)
        val insertEndIndex = selection.start + text.length

        // Apply active formatting to the inserted text
        if (currentTextStyle != SpanStyle()) {
            builder.addStyle(currentTextStyle, insertStartIndex, insertEndIndex)
        }

        builder.append(afterText)

        val newContent = builder.toAnnotatedString()
        addToHistory(title, newContent)
        content = newContent
        contentSelection = TextRange(insertEndIndex, insertEndIndex)
    }

    // Gallery picker launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val newImage = NoteImage(uri = it)
            noteImages = noteImages + newImage
            insertTextAtCursor("\n[🖼️ Image added - ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())}]\n")
            Toast.makeText(context, "Image added to note!", Toast.LENGTH_SHORT).show()
        }
    }

    // Multiple images picker launcher
    val multipleGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val newImages = uris.map { uri -> NoteImage(uri = uri) }
            noteImages = noteImages + newImages
            insertTextAtCursor("\n[🖼️ ${uris.size} images added - ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())}]\n")
            Toast.makeText(context, "${uris.size} images added to note!", Toast.LENGTH_SHORT).show()
        }
    }


    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(currentTheme.backgroundColor)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                // First row: Save, Undo, Redo, Share, More
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { saveNote() }) {
                            Icon(Icons.Default.Check, contentDescription = "Save", tint = Color.Black)
                        }
                        IconButton(onClick = { undo() }, enabled = historyIndex > 0) {
                            Icon(
                                painterResource(R.drawable.undo),
                                contentDescription = "Undo",
                                tint = if (historyIndex > 0) Color.Black else Color.Gray
                            )
                        }
                        IconButton(onClick = { redo() }, enabled = historyIndex < titleHistory.size - 1) {
                            Icon(
                                painterResource(R.drawable.redo),
                                contentDescription = "Redo",
                                tint = if (historyIndex < titleHistory.size - 1) Color.Black else Color.Gray
                            )
                        }
                    }
                    Row {
                        IconButton(onClick = { shareNote() }) {
                            Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.Black)
                        }
                        IconButton(onClick = { showMenu = !showMenu }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Color.Black)
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("Export as PDF") },
                                onClick = {
                                    Toast.makeText(context, "Export feature coming soon!", Toast.LENGTH_SHORT).show()
                                    showMenu = false
                                },
                                leadingIcon = {
                                    Icon(painterResource(R.drawable.pictureaspdf), contentDescription = null)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Duplicate") },
                                onClick = {
                                    scope.launch {
                                        viewModel.saveNote("Copy of ${title.text}", content.text, 0)
                                        Toast.makeText(context, "Note duplicated!", Toast.LENGTH_SHORT).show()
                                    }
                                    showMenu = false
                                },
                                leadingIcon = {
                                    Icon(painterResource(R.drawable.content_copy), contentDescription = null)
                                }
                            )
                            Divider()
                            DropdownMenuItem(
                                text = { Text("Delete", color = Color.Red) },
                                onClick = {
                                    currentNote?.let { note ->
                                        viewModel.deleteNote(note)
                                        onNavigateBack()
                                    }
                                    showMenu = false
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red)
                                }
                            )
                        }
                    }
                }

                // Second row: Date + Category
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(start = 12.dp, top = 4.dp)
                        .border(width = 0.3.dp, color = Color.Black, shape = RoundedCornerShape(16.dp))
                ) {
                    Text(
                        text = formatDate(currentNote?.createdAt ?: getCurrentDateTime()),
                        fontSize = 14.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(start = 5.dp)
                    )

                    Spacer(modifier = Modifier.width(130.dp))
                    Icon(
                        painterResource(R.drawable.folder),
                        contentDescription = "Category",
                        tint = Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    TextButton(onClick = { showCategoryMenu = true }, contentPadding = PaddingValues(0.dp)) {
                        Text(dropdowntext, fontSize = 14.sp, color = Color.Gray)
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Category dropdown", tint = Color.Gray, modifier = Modifier.size(16.dp))
                    }
                    DropdownMenu(expanded = showCategoryMenu, onDismissRequest = { showCategoryMenu = false }, modifier = Modifier.padding(start = 5.dp)) {
                        DropdownMenuItem(text = { Text("Personal") },
                            onClick = {
                                dropdowntext = "Personal"
                                showCategoryMenu = false
                            })
                        DropdownMenuItem(text = { Text("Work") },
                            onClick = {
                                dropdowntext = "Work"
                                showCategoryMenu = false
                            })
                        DropdownMenuItem(text = { Text("Ideas") },
                            onClick = {
                                dropdowntext = "Ideas"
                                showCategoryMenu = false
                            })
                        DropdownMenuItem(text = { Text("Uncategorized") },
                            onClick = {
                                dropdowntext = "Uncategorized"
                                showCategoryMenu = false
                            })
                    }
                }
            }
        },
        bottomBar = {
            BottomAppBar(
                containerColor = Color(0xFFD7CCC8),
                tonalElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { showFormattingDialog = true }) {
                        Text("Aa", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5D4037)))
                    }
                    IconButton(onClick = { showEmojiPicker = true }) {
                        Icon(Icons.Default.Face, contentDescription = "Emoji", tint = Color(0xFF5D4037))
                    }
                    IconButton(onClick = { showVoiceNoteDialog = true }) {
                        Icon(painterResource(R.drawable.mic), contentDescription = "Voice note", tint = Color(0xFF5D4037))
                    }
                    IconButton(onClick = { showCameraOptions = true }) {
                        Icon(painterResource(R.drawable.camera), contentDescription = "Camera", tint = Color(0xFF5D4037))
                    }
                    IconButton(onClick = { showChartDialog = true }) {
                        Icon(painterResource(R.drawable.bar_chart), contentDescription = "Charts", tint = Color(0xFF5D4037))
                    }
                    IconButton(onClick = { showSyncDialog = true }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color(0xFF5D4037))
                    }
                }
            }
        },
        containerColor = Color(currentTheme.backgroundColor.value)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Title field
            BasicTextField(
                value = title,
                onValueChange = { newTitle ->
                    if (newTitle.text != title.text) {
                        addToHistory(newTitle, content)
                        title = newTitle
                    }
                },
                textStyle = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723)),
                modifier = Modifier.fillMaxWidth(),
                cursorBrush = SolidColor(Color.Black),
                decorationBox = { innerTextField ->
                    if (title.text.isEmpty()) {
                        Text("Title", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    }
                    innerTextField()
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Image gallery section
            if (noteImages.isNotEmpty()) {
                Text(
                    "Attached Images",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF5D4037),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    items(noteImages) { noteImage ->
                        Card(
                            modifier = Modifier
                                .size(80.dp)
                                .clickable {
                                    selectedImageUri = noteImage.uri
                                    showImageDialog = true
                                },
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Box {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(noteImage.uri)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "Note image",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )

                                // Delete button
                                IconButton(
                                    onClick = {
                                        noteImages = noteImages.filter { it.id != noteImage.id }
                                        Toast.makeText(context, "Image removed", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(24.dp)
                                        .background(
                                            Color.Black.copy(alpha = 0.6f),
                                            RoundedCornerShape(12.dp)
                                        )
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Remove image",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Enhanced content field with styled input
            BasicTextField(
                value = TextFieldValue(content, selection = contentSelection),
                onValueChange = { newValue ->
                    if (newValue.text != content.text) {
                        val newText = newValue.text
                        val oldText = content.text
                        val cursorPosition = newValue.selection.start

                        // Check if text was added
                        if (newText.length > oldText.length) {
                            val addedTextLength = newText.length - oldText.length
                            val insertPosition = cursorPosition - addedTextLength
                            val addedText = newText.substring(insertPosition, cursorPosition)

                            // Create new content with styling
                            val builder = AnnotatedString.Builder()

                            // Copy existing styles
                            content.spanStyles.forEach { span ->
                                when {
                                    span.end <= insertPosition -> {
                                        // Style is before insertion point
                                        builder.addStyle(span.item, span.start, span.end)
                                    }
                                    span.start >= insertPosition -> {
                                        // Style is after insertion point - shift it
                                        builder.addStyle(span.item, span.start + addedTextLength, span.end + addedTextLength)
                                    }
                                    else -> {
                                        // Style spans across insertion point - split it
                                        builder.addStyle(span.item, span.start, insertPosition)
                                        builder.addStyle(span.item, insertPosition + addedTextLength, span.end + addedTextLength)
                                    }
                                }
                            }

                            // Add the new text
                            builder.append(newText)

                            // Apply active formatting to new text
                            if (currentTextStyle != SpanStyle() && addedText.isNotBlank()) {
                                builder.addStyle(currentTextStyle, insertPosition, cursorPosition)
                            }

                            val styledContent = builder.toAnnotatedString()
                            addToHistory(title, styledContent)
                            content = styledContent
                        } else {
                            // Text was deleted or replaced
                            addToHistory(title, AnnotatedString(newText))
                            content = AnnotatedString(newText)
                        }
                    }
                    contentSelection = newValue.selection
                },
                textStyle = TextStyle(
                    fontSize = 16.sp,
                    color = Color(0xFF3E2723)
                ),
                modifier = Modifier
                    .weight(1f)
                    .background(Color(currentTheme.backgroundColor.value)),
                cursorBrush = SolidColor(Color.Black),
                decorationBox = { innerTextField ->
                    Column {
                        // Active formatting indicator
                        if (activeFormats.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 4.dp),
                                horizontalArrangement = Arrangement.Start
                            ) {
                                Text(
                                    "Active formats: ",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                                activeFormats.forEach { format ->
                                    Text(
                                        when(format) {
                                            "bold" -> "B"
                                            "italic" -> "I"
                                            "underline" -> "U"
                                            "strikethrough" -> "S"
                                            "code" -> "Code"
                                            else -> format
                                        },
                                        fontSize = 12.sp,
                                        color = Color(0xFF5D4037),
                                        fontWeight = if (format == "bold") FontWeight.Bold else FontWeight.Normal,
                                        fontStyle = if (format == "italic") FontStyle.Italic else FontStyle.Normal,
                                        textDecoration = when(format) {
                                            "underline" -> TextDecoration.Underline
                                            "strikethrough" -> TextDecoration.LineThrough
                                            else -> TextDecoration.None
                                        },
                                        fontFamily = if (format == "code") FontFamily.Monospace else FontFamily.Default,
                                        modifier = Modifier
                                            .padding(end = 8.dp)
                                            .background(
                                                Color.Gray.copy(alpha = 0.2f),
                                                RoundedCornerShape(4.dp)
                                            )
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                            .clickable {
                                                activeFormats = activeFormats - format
                                                updateCurrentTextStyle()
                                            }
                                    )
                                }
                            }
                        }

                        // Content field
                        Box {
                            if (content.text.isEmpty()) {
                                Text("Note here", fontSize = 16.sp, color = Color.Gray)
                            }
                            innerTextField()
                        }
                    }
                }
            )
        }
    }

    // Updated Text Formatting Dialog with toggle indicators
    if (showFormattingDialog) {
        AlertDialog(
            onDismissRequest = { showFormattingDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    // Clear all active formats when closing dialog
                    activeFormats = setOf()
                    updateCurrentTextStyle()
                    showFormattingDialog = false
                }) {
                    Text("Done")
                }
            },
            title = {
                Column {
                    Text("Text Formatting", fontWeight = FontWeight.Bold)
                    if (activeFormats.isNotEmpty()) {
                        Text(
                            "Active: ${activeFormats.joinToString(", ")}",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Text("Basic Formatting", fontWeight = FontWeight.Medium, fontSize = 16.sp)
                        Text("Tap to toggle format for new text, or select text first", fontSize = 12.sp, color = Color.Gray)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    formatSelectedText("bold")
                                    updateCurrentTextStyle()
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (activeFormats.contains("bold"))
                                        Color(0xFF5D4037).copy(alpha = 0.2f)
                                    else Color.Transparent
                                )
                            ) {
                                Text("B", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    formatSelectedText("italic")
                                    updateCurrentTextStyle()
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (activeFormats.contains("italic"))
                                        Color(0xFF5D4037).copy(alpha = 0.2f)
                                    else Color.Transparent
                                )
                            ) {
                                Text("I", fontStyle = FontStyle.Italic)
                            }
                            OutlinedButton(
                                onClick = {
                                    formatSelectedText("underline")
                                    updateCurrentTextStyle()
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (activeFormats.contains("underline"))
                                        Color(0xFF5D4037).copy(alpha = 0.2f)
                                    else Color.Transparent
                                )
                            ) {
                                Text("U", textDecoration = TextDecoration.Underline)
                            }
                            OutlinedButton(
                                onClick = {
                                    formatSelectedText("strikethrough")
                                    updateCurrentTextStyle()
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (activeFormats.contains("strikethrough"))
                                        Color(0xFF5D4037).copy(alpha = 0.2f)
                                    else Color.Transparent
                                )
                            ) {
                                Text("S", textDecoration = TextDecoration.LineThrough)
                            }
                        }
                    }

                    item {
                        Text("Special Formats", fontWeight = FontWeight.Medium, fontSize = 16.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    formatSelectedText("code")
                                    updateCurrentTextStyle()
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (activeFormats.contains("code"))
                                        Color(0xFF5D4037).copy(alpha = 0.2f)
                                    else Color.Transparent
                                )
                            ) {
                                Text("Code", fontFamily = FontFamily.Monospace)
                            }
                            OutlinedButton(onClick = { formatSelectedText("quote") }) {
                                Text("Quote")
                            }
                        }
                    }

                    item {
                        Text("Lists", fontWeight = FontWeight.Medium, fontSize = 16.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { formatSelectedText("bullet") }) {
                                Text("• List")
                            }
                            OutlinedButton(onClick = { formatSelectedText("number") }) {
                                Text("1. List")
                            }
                        }
                    }

                    item {
                        Divider()
                        TextButton(
                            onClick = {
                                activeFormats = setOf()
                                updateCurrentTextStyle()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Clear All Active Formats")
                        }
                    }
                }
            }
        )
    }

    // Emoji Picker Dialog
    if (showEmojiPicker) {
        AlertDialog(
            onDismissRequest = { showEmojiPicker = false },
            confirmButton = {
                TextButton(onClick = { showEmojiPicker = false }) {
                    Text("Done")
                }
            },
            title = { Text("Pick Emoji", fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val emojiCategories = mapOf(
                        "Faces" to listOf("😀", "😂", "😍", "😭", "😎", "🤔", "😱", "🥰", "😤", "🙄"),
                        "Objects" to listOf("📱", "💻", "🎉", "🔥", "✨", "💡", "🎯", "🏆", "⭐", "💎"),
                        "Nature" to listOf("🌟", "🌙", "☀️", "🌈", "🌸", "🌺", "🍀", "🌴", "🦋", "🐱"),
                        "Food" to listOf("🍕", "🍔", "🍟", "🍰", "🧁", "🍫", "☕", "🥤", "🍎", "🥑")
                    )

                    emojiCategories.forEach { (category, emojis) ->
                        item {
                            Text(category, fontWeight = FontWeight.Medium, fontSize = 16.sp)
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(emojis) { emoji ->
                                    Text(
                                        emoji,
                                        fontSize = 24.sp,
                                        modifier = Modifier
                                            .padding(4.dp)
                                            .clickable {
                                                insertTextAtCursor(emoji)
                                                showEmojiPicker = false
                                            }
                                            .background(
                                                Color.Gray.copy(alpha = 0.1f),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .padding(8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        )
    }

    // Voice Note Dialog
    if (showVoiceNoteDialog) {
        AlertDialog(
            onDismissRequest = { showVoiceNoteDialog = false },
            confirmButton = {
                TextButton(onClick = { showVoiceNoteDialog = false }) {
                    Text("Close")
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.mic), contentDescription = null, tint = Color(0xFF5D4037))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Voice Note", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (isRecording) {
                        Text(
                            "Recording: ${recordingTime}s",
                            fontSize = 18.sp,
                            color = Color.Red
                        )
                        CircularProgressIndicator(
                            color = Color.Red,
                            modifier = Modifier.size(50.dp)
                        )
                        Button(
                            onClick = {
                                isRecording = false
                                insertTextAtCursor("\n[Voice Note - ${recordingTime}s recorded]\n")
                                Toast.makeText(context, "Voice note saved!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                        ) {
                            Icon(painterResource(R.drawable.stop), contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Stop Recording")
                        }
                    } else {
                        Text("Tap to start recording", fontSize = 16.sp)
                        Button(
                            onClick = { isRecording = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5D4037))
                        ) {
                            Icon(painterResource(R.drawable.mic), contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Start Recording")
                        }
                    }
                    Text(
                        "Note: This is a demo. Actual voice recording would require audio permissions.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        )
    }

    if (showCameraOptions) {
        AlertDialog(
            onDismissRequest = { showCameraOptions = false },
            confirmButton = {
                TextButton(onClick = { showCameraOptions = false }) {
                    Text("Cancel")
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.camera), contentDescription = null, tint = Color(0xFF5D4037))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Media Options", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = {
                            galleryLauncher.launch("image/*")
                            showCameraOptions = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5D4037))
                    ) {
                        Icon(painterResource(R.drawable.photolibrary), contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Choose from Gallery", color = Color.White)
                    }

                    Button(
                        onClick = {
                            multipleGalleryLauncher.launch("image/*")
                            showCameraOptions = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8D6E63))
                    ) {
                        Icon(painterResource(R.drawable.photolibrary), contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Choose Multiple Images", color = Color.White)
                    }
                }
            }
        )
    }

    // Image View Dialog - NEW
    if (showImageDialog && selectedImageUri != null) {
        AlertDialog(
            onDismissRequest = {
                showImageDialog = false
                selectedImageUri = null
            },
            confirmButton = {
                TextButton(onClick = {
                    showImageDialog = false
                    selectedImageUri = null
                }) {
                    Text("Close")
                }
            },
            title = { Text("Image Preview") },
            text = {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(selectedImageUri)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Full image preview",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Fit
                )
            }
        )
    }

    // Charts and Tables Dialog
    if (showChartDialog) {
        AlertDialog(
            onDismissRequest = { showChartDialog = false },
            confirmButton = {
                TextButton(onClick = { showChartDialog = false }) {
                    Text("Done")
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.bar_chart), contentDescription = null, tint = Color(0xFF5D4037))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Charts & Tables", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Insert Template:", fontWeight = FontWeight.Medium)
                    Button(
                        onClick = {
                            val table = """
                                
                                | Column 1 | Column 2 | Column 3 |
                                |----------|----------|----------|
                                | Data 1   | Data 2   | Data 3   |
                                | Data 4   | Data 5   | Data 6   |
                                
                            """.trimIndent()
                            insertTextAtCursor(table)
                            showChartDialog = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("📊 Insert Table")
                    }
                    Button(
                        onClick = {
                            val checklist = """
                                
                                ✅ Task 1 - Completed
                                ⭕ Task 2 - In Progress  
                                ❌ Task 3 - Not Started
                                
                            """.trimIndent()
                            insertTextAtCursor(checklist)
                            showChartDialog = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("✅ Insert Checklist")
                    }
                    Button(
                        onClick = {
                            val chart = """
                                
                                📈 Sales Chart:
                                January: ████████░░ 80%
                                February: ██████░░░░ 60%
                                March: ██████████ 100%
                                
                            """.trimIndent()
                            insertTextAtCursor(chart)
                            showChartDialog = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("📈 Insert Progress Chart")
                    }
                    Button(
                        onClick = {
                            val schedule = """
                                
                                📅 Daily Schedule:
                                9:00 AM - Morning Meeting
                                11:00 AM - Project Review  
                                2:00 PM - Client Call
                                4:00 PM - Team Standup
                                
                            """.trimIndent()
                            insertTextAtCursor(schedule)
                            showChartDialog = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("📅 Insert Schedule")
                    }
                }
            }
        )
    }

    // Sync Dialog
    if (showSyncDialog) {
        AlertDialog(
            onDismissRequest = { if (!isSyncing) showSyncDialog = false },
            confirmButton = {
                if (!isSyncing) {
                    TextButton(onClick = { showSyncDialog = false }) {
                        Text("Close")
                    }
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.sync), contentDescription = null, tint = Color(0xFF5D4037))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sync Options", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                if (isSyncing) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("Syncing to cloud...", fontSize = 16.sp)
                        LinearProgressIndicator(
                            progress = syncProgress,
                            modifier = Modifier.fillMaxWidth(),
                            color = Color(0xFF5D4037)
                        )
                        Text("${(syncProgress * 100).toInt()}%", fontSize = 14.sp, color = Color.Gray)
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Choose sync option:", fontWeight = FontWeight.Medium)
                        Button(
                            onClick = {
                                isSyncing = true
                                scope.launch {
                                    saveNote()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(painterResource(R.drawable.cloud_upload), contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Sync to Cloud")
                        }
                        Button(
                            onClick = {
                                Toast.makeText(context, "Downloading latest notes...", Toast.LENGTH_SHORT).show()
                                showSyncDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(painterResource(R.drawable.cloud_download), contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Download from Cloud")
                        }
                        Button(
                            onClick = {
                                Toast.makeText(context, "Auto-sync enabled!", Toast.LENGTH_SHORT).show()
                                showSyncDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(painterResource(R.drawable.autorenew), contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Enable Auto-Sync")
                        }
                        Divider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Last sync:", fontSize = 14.sp, color = Color.Gray)
                            Text(
                                SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date()),
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }
                        Text(
                            "Note: This is a demo sync feature. Real implementation would connect to cloud storage.",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        )
    }
}

