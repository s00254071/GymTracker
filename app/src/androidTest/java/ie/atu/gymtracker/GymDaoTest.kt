package ie.atu.gymtracker

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

// tests the Room database Create, Read, Update and Delete
// uses an in-memory database so it never touches the real app data
@RunWith(AndroidJUnit4::class)
class GymDaoTest {

    private lateinit var db: GymDatabase
    private lateinit var dao: GymDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, GymDatabase::class.java).build()
        dao = db.gymDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun addAndReadWorkout() = runBlocking {
        val id = dao.addWorkout(Workout(name = "Arm Day")).toInt()
        dao.addExercises(listOf(Exercise(workoutId = id, name = "Curl", sets = 3, reps = 12, weight = 10)))

        val list = dao.getWorkouts().first()

        assertEquals(1, list.size)
        assertEquals("Arm Day", list[0].workout.name)
        assertEquals("Curl", list[0].exercises[0].name)
    }

    @Test
    fun updateWorkoutName() = runBlocking {
        val id = dao.addWorkout(Workout(name = "Arm Day")).toInt()

        dao.updateWorkout(Workout(id = id, name = "Arms and Abs"))

        val list = dao.getWorkouts().first()
        assertEquals("Arms and Abs", list[0].workout.name)
    }

    @Test
    fun deleteWorkoutAndExercises() = runBlocking {
        val id = dao.addWorkout(Workout(name = "Arm Day")).toInt()
        dao.addExercises(listOf(Exercise(workoutId = id, name = "Curl", sets = 3, reps = 12, weight = 10)))

        dao.deleteExercises(id)
        dao.deleteWorkout(Workout(id = id, name = "Arm Day"))

        val list = dao.getWorkouts().first()
        assertTrue(list.isEmpty())
    }

    @Test
    fun countSessionsForADay() = runBlocking {
        dao.addSession(Session(workoutName = "Leg Day", date = "2026-12-16", done = 3, total = 3))
        dao.addSession(Session(workoutName = "Push Day", date = "2026-12-15", done = 2, total = 3))

        assertEquals(1, dao.countSessionsOn("2026-12-16"))
    }
}
