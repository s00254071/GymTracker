package ie.atu.gymtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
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
            // one ViewModel for the whole app, it survives rotation
            val vm: GymViewModel = viewModel()
            val autoDark by vm.autoDark.collectAsState()
            val lux = rememberLightLevel()

            // auto dark mode: under 10 lux counts as a dark room
            // if it's off (or there's no light sensor) just follow the phone's own setting
            val dark = if (autoDark && lux >= 0) lux < 10 else isSystemInDarkTheme()

            GymTrackerTheme(darkTheme = dark) {
                GymApp(vm, lux)
            }
        }
    }
}

@Composable
fun GymApp(vm: GymViewModel, lux: Float) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { BottomBar(navController) }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {
            composable("home") { HomeScreen(navController, vm) }
            composable("workouts") { WorkoutsScreen(navController, vm) }
            composable("history") { HistoryScreen(vm) }
            composable("settings") { SettingsScreen(vm, lux) }
            composable("add") { EditWorkoutScreen(navController, vm, null) }

            // only the workout id is passed, the screen gets the rest from the ViewModel
            composable("detail/{id}") { entry ->
                val id = entry.arguments?.getString("id")?.toInt() ?: 0
                DetailScreen(navController, vm, id)
            }
            composable("edit/{id}") { entry ->
                val id = entry.arguments?.getString("id")?.toInt() ?: 0
                EditWorkoutScreen(navController, vm, id)
            }
            composable("log/{id}") { entry ->
                val id = entry.arguments?.getString("id")?.toInt() ?: 0
                LogSessionScreen(navController, vm, id)
            }
            composable("camera/{id}") { entry ->
                val id = entry.arguments?.getString("id")?.toInt() ?: 0
                CameraScreen(navController, vm, id)
            }
        }
    }
}

@Composable
fun BottomBar(navController: NavController) {
    val entry by navController.currentBackStackEntryAsState()
    val page = entry?.destination?.route

    NavigationBar {
        NavigationBarItem(
            selected = page == "home",
            onClick = { goTo(navController, "home") },
            icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = page == "workouts",
            onClick = { goTo(navController, "workouts") },
            icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Workouts") },
            label = { Text("Workouts") }
        )
        NavigationBarItem(
            selected = page == "history",
            onClick = { goTo(navController, "history") },
            icon = { Icon(Icons.Filled.DateRange, contentDescription = "History") },
            label = { Text("History") }
        )
        NavigationBarItem(
            selected = page == "settings",
            onClick = { goTo(navController, "settings") },
            icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") },
            label = { Text("Settings") }
        )
    }
}

fun goTo(navController: NavController, page: String) {
    navController.navigate(page) {
        popUpTo("home")
        launchSingleTop = true
    }
}
