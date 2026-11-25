package ie.atu.gymtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import ie.atu.gymtracker.ui.theme.GymTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GymTrackerTheme {
                GymApp()
            }
        }
    }
}

@Composable
fun GymApp() {
    val navController = rememberNavController()

    // the page we're on right now
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentPage = backStackEntry?.destination?.route

    // bottom nav only shows on these 4 pages
    val showBottomBar = currentPage == "home" || currentPage == "workouts" ||
            currentPage == "history" || currentPage == "settings"

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(navController, currentPage)
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "onboarding",
            modifier = Modifier.padding(padding)
        ) {
            composable("onboarding") { OnboardingPage(navController) }
            composable("home") { HomePage(navController) }
            composable("workouts") { WorkoutsPage(navController) }
            composable("workout_detail") { WorkoutDetailPage(navController) }
            composable("add_workout") { AddWorkoutPage(navController) }
            composable("log_session") { LogSessionPage(navController) }
            composable("camera") { CameraPage(navController) }
            composable("history") { HistoryPage() }
            composable("settings") { SettingsPage() }
        }
    }
}

@Composable
fun BottomNavBar(navController: NavController, currentPage: String?) {
    NavigationBar {
        NavigationBarItem(
            selected = currentPage == "home",
            onClick = { goToTab(navController, "home") },
            icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = currentPage == "workouts",
            onClick = { goToTab(navController, "workouts") },
            icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Workouts") },
            label = { Text("Workouts") }
        )
        NavigationBarItem(
            selected = currentPage == "history",
            onClick = { goToTab(navController, "history") },
            icon = { Icon(Icons.Filled.DateRange, contentDescription = "History") },
            label = { Text("History") }
        )
        NavigationBarItem(
            selected = currentPage == "settings",
            onClick = { goToTab(navController, "settings") },
            icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") },
            label = { Text("Settings") }
        )
    }
}

// opens a tab without stacking loads of copies of the same page
fun goToTab(navController: NavController, page: String) {
    navController.navigate(page) {
        popUpTo("home")
        launchSingleTop = true
    }
}