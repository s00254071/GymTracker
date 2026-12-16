package ie.atu.gymtracker

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import java.io.File

// ---------- HOME ----------

@Composable
fun HomeScreen(navController: NavController, vm: GymViewModel) {
    val workouts by vm.workouts.collectAsState()
    val sessions by vm.sessions.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Today", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Your progress", style = MaterialTheme.typography.titleMedium)
                Text("Workouts saved: ${workouts.size}")
                Text("Sessions done: ${sessions.size}")

                if (sessions.isNotEmpty()) {
                    val last = sessions[0]
                    Text("Last session: ${last.workoutName} on ${last.date}")
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { goTo(navController, "workouts") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Start a workout")
        }
    }
}

// ---------- WORKOUTS LIST ----------

@Composable
fun WorkoutsScreen(navController: NavController, vm: GymViewModel) {
    val workouts by vm.workouts.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("My Workouts", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { navController.navigate("add") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Workout")
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (workouts.isEmpty()) {
            Text("No workouts yet. Tap Add Workout to make one.")
        }

        LazyColumn {
            items(workouts) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clickable { navController.navigate("detail/${item.workout.id}") }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(item.workout.name, style = MaterialTheme.typography.titleMedium)
                        Text("${item.exercises.size} exercises")
                    }
                }
            }
        }
    }
}

// ---------- WORKOUT DETAIL ----------

@Composable
fun DetailScreen(navController: NavController, vm: GymViewModel, id: Int) {
    val workouts by vm.workouts.collectAsState()
    val item = workouts.find { it.workout.id == id }
    var showDeleteBox by rememberSaveable { mutableStateOf(false) }

    if (item == null) {
        Text("Workout not found", modifier = Modifier.padding(16.dp))
        return
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(item.workout.name, style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            // progress photo at the top if there is one
            if (item.workout.photo != "") {
                item {
                    AsyncImage(
                        model = File(item.workout.photo),
                        contentDescription = "Progress photo for ${item.workout.name}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(200.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            items(item.exercises) { exercise ->
                ExerciseCard(exercise)
            }
        }

        Button(
            onClick = { navController.navigate("log/$id") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Start Session")
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { navController.navigate("edit/$id") },
                modifier = Modifier.weight(1f)
            ) {
                Text("Edit")
            }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
                onClick = { showDeleteBox = true },
                modifier = Modifier.weight(1f)
            ) {
                Text("Delete")
            }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
                onClick = { navController.navigate("camera/$id") },
                modifier = Modifier.weight(1f)
            ) {
                Text("Photo")
            }
        }

        OutlinedButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back")
        }
    }

    // asks first so you don't delete by accident
    if (showDeleteBox) {
        AlertDialog(
            onDismissRequest = { showDeleteBox = false },
            title = { Text("Delete workout?") },
            text = { Text("${item.workout.name} will be removed.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteBox = false
                    navController.popBackStack()
                    vm.deleteWorkout(item)
                }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteBox = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ExerciseCard(exercise: Exercise) {
    Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(exercise.name, style = MaterialTheme.typography.titleMedium)
            Text("${exercise.sets} sets x ${exercise.reps} reps - ${exercise.weight} kg")
        }
    }
}

// ---------- ADD / EDIT WORKOUT ----------

@Composable
fun EditWorkoutScreen(navController: NavController, vm: GymViewModel, id: Int?) {
    val workouts by vm.workouts.collectAsState()
    // id is null when adding a new workout
    val item = if (id == null) null else workouts.find { it.workout.id == id }

    // rememberSaveable so what you typed is still there after rotating the phone
    var name by rememberSaveable { mutableStateOf(item?.workout?.name ?: "") }
    var exercises by rememberSaveable { mutableStateOf(item?.exercises?.toList() ?: listOf()) }

    // boxes for adding a new exercise
    var exName by rememberSaveable { mutableStateOf("") }
    var sets by rememberSaveable { mutableStateOf("") }
    var reps by rememberSaveable { mutableStateOf("") }
    var weight by rememberSaveable { mutableStateOf("") }

    var error by rememberSaveable { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (item == null) {
            Text("Add Workout", style = MaterialTheme.typography.headlineMedium)
        } else {
            Text("Edit Workout", style = MaterialTheme.typography.headlineMedium)
        }
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Workout name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text("Exercises", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(exercises) { exercise ->
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    Row(
                        modifier = Modifier.padding(start = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(exercise.name, style = MaterialTheme.typography.titleMedium)
                            Text("${exercise.sets} x ${exercise.reps} - ${exercise.weight} kg")
                        }
                        TextButton(onClick = { exercises = exercises - exercise }) {
                            Text("Remove")
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = exName,
                    onValueChange = { exName = it },
                    label = { Text("Exercise name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    NumberBox("Sets", sets, { sets = it }, Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(8.dp))
                    NumberBox("Reps", reps, { reps = it }, Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(8.dp))
                    NumberBox("kg", weight, { weight = it }, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        val problem = checkExercise(exName, sets, reps, weight)
                        if (problem != "") {
                            error = problem
                        } else {
                            // workoutId gets set properly when the workout is saved
                            exercises = exercises + Exercise(
                                workoutId = 0,
                                name = exName,
                                sets = sets.toInt(),
                                reps = reps.toInt(),
                                weight = weight.toInt()
                            )
                            exName = ""
                            sets = ""
                            reps = ""
                            weight = ""
                            error = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ Add Exercise")
                }
            }
        }

        if (error != "") {
            Text(error, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = {
                val problem = checkWorkout(name, exercises.size)
                if (problem != "") {
                    error = problem
                } else {
                    vm.saveWorkout(item?.workout, name, exercises)
                    navController.popBackStack()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save")
        }

        OutlinedButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel")
        }
    }
}

@Composable
fun NumberBox(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier
    )
}

// ---------- LOG SESSION ----------

@Composable
fun LogSessionScreen(navController: NavController, vm: GymViewModel, id: Int) {
    val workouts by vm.workouts.collectAsState()
    val item = workouts.find { it.workout.id == id }

    // the positions of the exercises that are ticked, saved so rotating keeps them
    var ticked by rememberSaveable { mutableStateOf(listOf<Int>()) }

    if (item == null) {
        Text("Workout not found", modifier = Modifier.padding(16.dp))
        return
    }

    // proximity sensor: waving over the phone ticks the next exercise that isn't done
    val hasProximity = rememberProximityWave {
        val next = item.exercises.indices.firstOrNull { it !in ticked }
        if (next != null) {
            ticked = ticked + next
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(item.workout.name, style = MaterialTheme.typography.headlineMedium)
        Text("Tick each exercise when you finish it")

        if (hasProximity) {
            Text(
                "Hands full? Wave your hand over the top of the phone to tick the next one.",
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            Text("Proximity sensor not available on this phone")
        }
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            itemsIndexed(item.exercises) { index, exercise ->
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = index in ticked,
                            onCheckedChange = { checked ->
                                ticked = if (checked) ticked + index else ticked - index
                            }
                        )
                        Column {
                            Text(exercise.name, style = MaterialTheme.typography.titleMedium)
                            Text("${exercise.sets} x ${exercise.reps} - ${exercise.weight} kg")
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                vm.logSession(item.workout.name, ticked.size, item.exercises.size)
                goTo(navController, "history")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Finish Session")
        }

        OutlinedButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel")
        }
    }
}

// ---------- HISTORY ----------

@Composable
fun HistoryScreen(vm: GymViewModel) {
    val sessions by vm.sessions.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("History", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        if (sessions.isEmpty()) {
            Text("No sessions yet. Finish a workout and it will show here.")
        }

        LazyColumn {
            items(sessions) { session ->
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(session.workoutName, style = MaterialTheme.typography.titleMedium)
                        Text(session.date)
                        Text("${session.done} of ${session.total} exercises done")
                    }
                }
            }
        }
    }
}
