package com.example.notesapp

import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.notesapp.viewModel.NotesViewModel
import com.example.notesapp.viewModel.ThemeViewModel

@Composable
fun NotesApp(viewModel: NotesViewModel) {
    val navController = rememberNavController()
    val themeViewModel: ThemeViewModel = viewModel()
    NavHost(
        navController = navController,
        startDestination = "notes_list"
    ) {
        composable("notes_list") {
            NotesListScreen(
                viewModel = viewModel,
                themeViewModel = themeViewModel,
                onNoteClick = { noteId ->
                    navController.navigate("note_detail/$noteId")
                },
                onCreateNote = {
                    navController.navigate("note_detail/0")
                },
                onThemeSettingsClick = {
                    navController.navigate("theme_settings")
                }
            )
        }
        composable("note_detail/{noteId}") { backStackEntry ->
            val noteId = backStackEntry.arguments?.getString("noteId")?.toIntOrNull() ?: 0
            NoteDetailScreen(
                viewModel = viewModel,
                themeViewModel = themeViewModel,
                noteId = noteId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable("theme_settings") {
            ThemeSettingsScreen(
                themeViewModel = themeViewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}