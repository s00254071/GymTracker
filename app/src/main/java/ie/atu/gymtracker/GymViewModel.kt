package ie.atu.gymtracker

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate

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
