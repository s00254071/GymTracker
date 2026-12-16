package ie.atu.gymtracker

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.util.concurrent.TimeUnit

// one ViewModel shared by all the screens
// it sits between the screens and the database so the screens never touch Room directly
class GymViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = GymDatabase.get(app).gymDao()

    // the screens collect these and redraw when the database changes
    val workouts: StateFlow<List<WorkoutWithExercises>> =
        dao.getWorkouts().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val sessions: StateFlow<List<Session>> =
        dao.getSessions().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // settings are small so they're kept in SharedPreferences, not the database
    private val prefs = app.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private val _autoDark = MutableStateFlow(prefs.getBoolean("autoDark", false))
    val autoDark: StateFlow<Boolean> = _autoDark

    fun changeAutoDark(on: Boolean) {
        _autoDark.value = on
        prefs.edit().putBoolean("autoDark", on).apply()
    }

    // ---------- DAILY REMINDER (WorkManager) ----------

    private val workManager = WorkManager.getInstance(app)

    private val _reminder = MutableStateFlow(prefs.getBoolean("reminder", false))
    val reminder: StateFlow<Boolean> = _reminder

    // the last test run, so the settings screen can show if it worked
    val testResult: StateFlow<WorkInfo?> =
        workManager.getWorkInfosForUniqueWorkFlow("test_reminder")
            .map { it.firstOrNull() }
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun changeReminder(on: Boolean) {
        _reminder.value = on
        prefs.edit().putBoolean("reminder", on).apply()

        if (on) {
            // don't run when the battery is low, a reminder isn't worth draining it
            val constraints = Constraints.Builder()
                .setRequiresBatteryNotLow(true)
                .build()

            val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
                .setConstraints(constraints)
                .build()

            // KEEP means it won't add a second one if it's already scheduled
            workManager.enqueueUniquePeriodicWork("daily_reminder", ExistingPeriodicWorkPolicy.KEEP, request)
        } else {
            workManager.cancelUniqueWork("daily_reminder")
        }
    }

    // runs the same worker once straight away, so you can see it working
    fun testReminder() {
        val request = OneTimeWorkRequestBuilder<ReminderWorker>().build()
        workManager.enqueueUniqueWork("test_reminder", ExistingWorkPolicy.REPLACE, request)
    }

    // old is null when it's a brand new workout
    fun saveWorkout(old: Workout?, name: String, exercises: List<Exercise>) {
        viewModelScope.launch {
            val id: Int
            if (old == null) {
                id = dao.addWorkout(Workout(name = name)).toInt()
            } else {
                id = old.id
                dao.updateWorkout(old.copy(name = name))
            }
            // easiest way to update the exercises is to clear them and add the new list
            dao.deleteExercises(id)
            dao.addExercises(exercises.map { it.copy(id = 0, workoutId = id) })
        }
    }

    fun deleteWorkout(item: WorkoutWithExercises) {
        viewModelScope.launch {
            deletePhotoFile(item.workout.photo)
            dao.deleteExercises(item.workout.id)
            dao.deleteWorkout(item.workout)
        }
    }

    fun setPhoto(workout: Workout, path: String) {
        viewModelScope.launch {
            // get rid of the old photo so they don't pile up
            deletePhotoFile(workout.photo)
            dao.updateWorkout(workout.copy(photo = path))
        }
    }

    private fun deletePhotoFile(path: String) {
        if (path != "") {
            File(path).delete()
        }
    }

    fun logSession(workoutName: String, done: Int, total: Int) {
        viewModelScope.launch {
            dao.addSession(Session(workoutName = workoutName, date = LocalDate.now().toString(), done = done, total = total))
        }
    }
}
