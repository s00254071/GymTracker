package ie.atu.gymtracker

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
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

// the main pages, used by both the bottom bar and the side rail
data class Page(val route: String, val label: String, val icon: ImageVector)

val pages = listOf(
    Page("home", "Home", Icons.Filled.Home),
    Page("workouts", "Workouts", Icons.AutoMirrored.Filled.List),
    Page("history", "History", Icons.Filled.DateRange),
    Page("settings", "Settings", Icons.Filled.Settings)
)

@Composable
fun GymApp(vm: GymViewModel, lux: Float) {
    val navController = rememberNavController()

    // in landscape the bar moves to the side so the screens keep their height
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        bottomBar = {
            if (!landscape) {
                BottomBar(navController)
            }
        }
    ) { padding ->
        Row(modifier = Modifier.padding(padding)) {
            if (landscape) {
                SideRail(navController)
            }

            NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier.weight(1f)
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
}

// portrait
@Composable
fun BottomBar(navController: NavController) {
    val entry by navController.currentBackStackEntryAsState()
    val current = entry?.destination?.route

    NavigationBar {
        for (page in pages) {
            NavigationBarItem(
                selected = current == page.route,
                onClick = { goTo(navController, page.route) },
                icon = { Icon(page.icon, contentDescription = page.label) },
                label = { Text(page.label) }
            )
        }
    }
}

// landscape
@Composable
fun SideRail(navController: NavController) {
    val entry by navController.currentBackStackEntryAsState()
    val current = entry?.destination?.route

    NavigationRail {
        for (page in pages) {
            NavigationRailItem(
                selected = current == page.route,
                onClick = { goTo(navController, page.route) },
                icon = { Icon(page.icon, contentDescription = page.label) },
                label = { Text(page.label) }
            )
        }
    }
}

fun goTo(navController: NavController, page: String) {
    navController.navigate(page) {
        popUpTo("home")
        launchSingleTop = true
    }
}
