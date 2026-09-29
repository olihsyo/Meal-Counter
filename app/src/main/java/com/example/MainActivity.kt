package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CreateMessScreen
import com.example.ui.screens.JoinMessScreen
import com.example.ui.screens.MainAppShell
import com.example.ui.screens.OnboardingScreen
import com.example.ui.theme.MealCounterTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val themeMode by viewModel.themeMode.collectAsState()
            val isDark = when (themeMode) {
                "light" -> false
                "dark" -> true
                else -> isSystemInDarkTheme()
            }

            MealCounterTheme(darkTheme = isDark) {
                AppNavigator(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun AppNavigator(viewModel: MainViewModel) {
    val context = LocalContext.current
    val sharedPrefs = remember(context) {
        context.getSharedPreferences("meal_counter_prefs", Context.MODE_PRIVATE)
    }

    val hasCompletedOnboardingInitial = remember {
        sharedPrefs.getBoolean("has_completed_onboarding", false)
    }

    val currentUser by viewModel.authRepo.currentUser.collectAsState()
    val isGuest by viewModel.authRepo.isGuest.collectAsState()
    val currentMess by viewModel.currentMess.collectAsState()

    val isAuthenticated = currentUser != null || isGuest

    // First use starts on the Welcome / Onboarding Screen!
    var showOnboarding by remember { mutableStateOf(!hasCompletedOnboardingInitial) }
    var currentFlow by remember {
        mutableStateOf(
            if (!hasCompletedOnboardingInitial) "onboarding"
            else if (!isAuthenticated) "auth"
            else "main"
        )
    }

    when {
        showOnboarding -> {
            OnboardingScreen(
                onFinishOnboarding = { action ->
                    sharedPrefs.edit().putBoolean("has_completed_onboarding", true).apply()
                    showOnboarding = false
                    when (action) {
                        "create_mess" -> currentFlow = "create_mess"
                        "join_mess" -> currentFlow = "join_mess"
                        "guest" -> {
                            viewModel.authRepo.continueAsGuest()
                            currentFlow = "main"
                        }
                        else -> {
                            currentFlow = if (isAuthenticated) "main" else "auth"
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        !isAuthenticated && currentFlow == "auth" -> {
            AuthScreen(
                authRepo = viewModel.authRepo,
                onAuthSuccess = { currentFlow = "main" },
                modifier = Modifier.fillMaxSize()
            )
        }

        currentFlow == "create_mess" -> {
            CreateMessScreen(
                onBack = {
                    if (isAuthenticated) {
                        currentFlow = "main"
                    } else {
                        showOnboarding = true
                        currentFlow = "onboarding"
                    }
                },
                onCreateMess = { name, address, currency, startDay ->
                    viewModel.createMess(name, address, currency, startDay)
                    currentFlow = "main"
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        currentFlow == "join_mess" -> {
            JoinMessScreen(
                onBack = {
                    if (isAuthenticated) {
                        currentFlow = "main"
                    } else {
                        showOnboarding = true
                        currentFlow = "onboarding"
                    }
                },
                onJoinMess = { code ->
                    viewModel.joinMess(code)
                    currentFlow = "main"
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        else -> {
            MainAppShell(
                viewModel = viewModel,
                onLogout = {
                    sharedPrefs.edit().putBoolean("has_completed_onboarding", false).apply()
                    showOnboarding = true
                    currentFlow = "onboarding"
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
