package com.example.notesapp.ui.theme
import androidx.compose.ui.graphics.Color

data class BackgroundTheme(
    val name: String,
    val backgroundColor: Color,
    val cardColor: Color,
    val topBarColor: Color,
    val fabColor: Color,
    val textPrimaryColor: Color,
    val textSecondaryColor: Color
)

object BackgroundThemes {
    val WARM_BEIGE = BackgroundTheme(
        name = "Warm Beige (Default)",
        backgroundColor = Color(0xFFF5E6D3),
        cardColor = Color(0xFFF5E6D3),
        topBarColor = Color(0xFFF5E6D3),
        fabColor = Color(0xFF8D6E63),
        textPrimaryColor = Color(0xFF3E2723),
        textSecondaryColor = Color(0xFF5D4037)
    )

    val OCEAN_BLUE = BackgroundTheme(
        name = "Ocean Blue",
        backgroundColor = Color(0xFFE3F2FD),
        cardColor = Color(0xFFE8F4FD),
        topBarColor = Color(0xFFE3F2FD),
        fabColor = Color(0xFF1976D2),
        textPrimaryColor = Color(0xFF0D47A1),
        textSecondaryColor = Color(0xFF1565C0)
    )

    val FOREST_GREEN = BackgroundTheme(
        name = "Forest Green",
        backgroundColor = Color(0xFFE8F5E8),
        cardColor = Color(0xFFEDF7ED),
        topBarColor = Color(0xFFE8F5E8),
        fabColor = Color(0xFF388E3C),
        textPrimaryColor = Color(0xFF1B5E20),
        textSecondaryColor = Color(0xFF2E7D32)
    )

    val SUNSET_ORANGE = BackgroundTheme(
        name = "Sunset Orange",
        backgroundColor = Color(0xFFFFF3E0),
        cardColor = Color(0xFFFFF8F1),
        topBarColor = Color(0xFFFFF3E0),
        fabColor = Color(0xFFF57C00),
        textPrimaryColor = Color(0xFFE65100),
        textSecondaryColor = Color(0xFFFF8F00)
    )

    val LAVENDER_PURPLE = BackgroundTheme(
        name = "Lavender Purple",
        backgroundColor = Color(0xFFF3E5F5),
        cardColor = Color(0xFFF8F0FA),
        topBarColor = Color(0xFFF3E5F5),
        fabColor = Color(0xFF7B1FA2),
        textPrimaryColor = Color(0xFF4A148C),
        textSecondaryColor = Color(0xFF6A1B9A)
    )

    val DARK_MODE = BackgroundTheme(
        name = "Dark Mode",
        backgroundColor = Color(0xFF121212),
        cardColor = Color(0xFF1E1E1E),
        topBarColor = Color(0xFF121212),
        fabColor = Color(0xFF6200EE),
        textPrimaryColor = Color(0xFFE0E0E0),
        textSecondaryColor = Color(0xFFB0B0B0)
    )

    val allThemes = listOf(
        WARM_BEIGE,
        OCEAN_BLUE,
        FOREST_GREEN,
        SUNSET_ORANGE,
        LAVENDER_PURPLE,
        DARK_MODE
    )
}