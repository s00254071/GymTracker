package ie.atu.gymtracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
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
            dao.deleteExercises(item.workout.id)
            dao.deleteWorkout(item.workout)
        }
    }

    fun logSession(workoutName: String, done: Int, total: Int) {
        viewModelScope.launch {
            dao.addSession(Session(workoutName = workoutName, date = LocalDate.now().toString(), done = done, total = total))
        }
    }
}
