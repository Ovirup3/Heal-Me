package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.ui.MainViewModel
import com.example.ui.MainViewModelFactory
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.theme.MidnightIndigo
import com.example.ui.theme.MoonlitLavender
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Setup local Room Database and Repository
        val database = AppDatabase.getDatabase(this)
        val repository = AppRepository(database.appDao())

        // Initialize ViewModel
        val viewModelFactory = MainViewModelFactory(application, repository)
        val viewModel = ViewModelProvider(this, viewModelFactory)[MainViewModel::class.java]

        setContent {
            MyApplicationTheme {
                val profileState by viewModel.userProfile.collectAsState()

                // State to control routing flow: loading, onboarding, landing
                var isCheckingProfile by remember { mutableStateOf(true) }
                var isOnboarded by remember { mutableStateOf(false) }

                LaunchedEffect(profileState) {
                    profileState?.let { profile ->
                        isOnboarded = profile.role != "Guest" && profile.name.isNotEmpty()
                        isCheckingProfile = false
                    } ?: run {
                        // If null, user profile does not exist yet (guest state)
                        isOnboarded = false
                        isCheckingProfile = false
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MidnightIndigo)
                ) {
                    when {
                        isCheckingProfile -> {
                            // Beautiful quiet loading indicator
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = MoonlitLavender)
                            }
                        }
                        isOnboarded -> {
                            LandingScreen(
                                viewModel = viewModel,
                                onSignOut = { isOnboarded = false }
                            )
                        }
                        else -> {
                            OnboardingScreen(
                                viewModel = viewModel,
                                onOnboarded = { isOnboarded = true }
                            )
                        }
                    }
                }
            }
        }
    }
}
