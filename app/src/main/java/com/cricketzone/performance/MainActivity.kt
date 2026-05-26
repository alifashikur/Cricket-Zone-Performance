package com.cricketzone.performance

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.FirebaseApp
import com.cricketzone.performance.data.repository.GroundRepository
import com.cricketzone.performance.data.repository.PerformanceRepository
import com.cricketzone.performance.data.repository.PlayerRepository
import com.cricketzone.performance.ui.navigation.AppNavigation
import com.cricketzone.performance.ui.theme.CricketZoneTheme
import com.cricketzone.performance.ui.viewmodel.AuthViewModel
import com.cricketzone.performance.util.AuthManager
import com.cricketzone.performance.util.FirebaseHelper
import com.cricketzone.performance.util.SampleDataSeeder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        enableEdgeToEdge()
        setContent {
            CricketZoneTheme {
                val authViewModel: AuthViewModel = viewModel()
                val userProfile by AuthManager.userProfile.collectAsState()
                val isLoggedIn = userProfile != null
                
                LaunchedEffect(isLoggedIn) {
                    if (isLoggedIn) {
                        try {
                            withContext(Dispatchers.IO) {
                                SampleDataSeeder.seedIfEmpty(FirebaseHelper.db)
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }

                AppNavigation(authViewModel)
            }
        }
    }
}
