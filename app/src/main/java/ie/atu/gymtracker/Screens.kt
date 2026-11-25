package ie.atu.gymtracker
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

// the heading at the top of each page
@Composable
fun PageTitle(title: String) {
    Text(text = title, style = MaterialTheme.typography.headlineMedium)
}

// same layout for every page so they all look the same
@Composable
fun Page(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        content()
    }
}

@Composable
fun BackButton(navController: NavController) {
    OutlinedButton(onClick = { navController.popBackStack() }) {
        Text("Back")
    }
}

@Composable
fun OnboardingPage(navController: NavController) {
    Page {
        PageTitle("Welcome")
        Text("Track every workout")
        Button(onClick = {
            // remove onboarding so the back button doesn't go back to it
            navController.navigate("home") {
                popUpTo("onboarding") { inclusive = true }
            }
        }) {
            Text("Get Started")
        }
    }
}

@Composable
fun HomePage(navController: NavController) {
    Page {
        PageTitle("Today")
        Button(onClick = { navController.navigate("log_session") }) {
            Text("Start Session")
        }
    }
}

@Composable
fun WorkoutsPage(navController: NavController) {
    Page {
        PageTitle("My Workouts")
        Button(onClick = { navController.navigate("workout_detail") }) {
            Text("Push Day")
        }
        Button(onClick = { navController.navigate("add_workout") }) {
            Text("+ Add Workout")
        }
    }
}

@Composable
fun WorkoutDetailPage(navController: NavController) {
    Page {
        PageTitle("Workout Detail")
        Button(onClick = { navController.navigate("log_session") }) {
            Text("Start Session")
        }
        Button(onClick = { navController.navigate("add_workout") }) {
            Text("Edit")
        }
        BackButton(navController)
    }
}

@Composable
fun AddWorkoutPage(navController: NavController) {
    Page {
        PageTitle("Add Workout")
        Button(onClick = { navController.popBackStack() }) {
            Text("Save")
        }
        BackButton(navController)
    }
}

@Composable
fun LogSessionPage(navController: NavController) {
    Page {
        PageTitle("Log Session")
        Button(onClick = { navController.navigate("camera") }) {
            Text("Add Progress Photo")
        }
        Button(onClick = { navController.navigate("history") }) {
            Text("Finish")
        }
        BackButton(navController)
    }
}

@Composable
fun CameraPage(navController: NavController) {
    Page {
        PageTitle("Progress Photo")
        BackButton(navController)
    }
}

@Composable
fun HistoryPage() {
    Page {
        PageTitle("History")
    }
}

@Composable
fun SettingsPage() {
    Page {
        PageTitle("Settings")
    }
}