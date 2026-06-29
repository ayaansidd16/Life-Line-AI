package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.database.AppDatabase
import com.example.data.repository.LifelineRepository
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.LifelineViewModel
import com.example.ui.viewmodel.LifelineViewModelFactory

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Initialize Room Database & Repository
    val database = AppDatabase.getDatabase(this)
    val repository = LifelineRepository(database.appDao())

    setContent {
      val viewModel: LifelineViewModel = viewModel(
        factory = LifelineViewModelFactory(application, repository)
      )

      val themePref by viewModel.themePreference.collectAsState()
      val darkTheme = when (themePref) {
        "LIGHT" -> false
        "DARK" -> true
        else -> isSystemInDarkTheme()
      }

      MyApplicationTheme(darkTheme = darkTheme) {
        val navController = rememberNavController()

        NavHost(
          navController = navController,
          startDestination = Routes.SPLASH
        ) {
          composable(Routes.SPLASH) {
            SplashScreen(navController)
          }
          composable(Routes.HOME) {
            HomeScreen(navController, viewModel)
          }
          composable(Routes.AI_ASSISTANT) {
            AIEmergencyScreen(navController, viewModel)
          }
          composable(Routes.VOICE_EMERGENCY) {
            VoiceEmergencyScreen(navController, viewModel)
          }
          composable(Routes.IMAGE_ANALYSIS) {
            ImageAnalysisScreen(navController, viewModel)
          }
          composable(Routes.FIRST_AID_LIBRARY) {
            FirstAidLibraryScreen(navController)
          }
          composable(Routes.NEARBY_HOSPITALS) {
            NearbyHospitalsScreen(navController, viewModel)
          }
          composable(Routes.PROFILE) {
            PersonalProfileScreen(navController, viewModel)
          }
          composable(Routes.SESSION_HISTORY) {
            SessionHistoryScreen(navController, viewModel)
          }
          composable(Routes.MEDICINE_REMINDER) {
            MedicineReminderScreen(navController, viewModel)
          }
          composable(Routes.SETTINGS) {
            SettingsScreen(navController, viewModel)
          }
        }
      }
    }
  }
}

