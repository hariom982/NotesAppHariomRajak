package com.example.notesapp.viewModel

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import com.example.notesapp.ui.theme.BackgroundTheme
import com.example.notesapp.ui.theme.BackgroundThemes

class ThemeViewModel : ViewModel() {
    private val _currentTheme = mutableStateOf(BackgroundThemes.WARM_BEIGE)
    val currentTheme: State<BackgroundTheme> = _currentTheme

    fun setTheme(theme: BackgroundTheme) {
        _currentTheme.value = theme
    }
}