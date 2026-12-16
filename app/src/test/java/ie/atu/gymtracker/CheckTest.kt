package ie.atu.gymtracker

import org.junit.Assert.assertEquals
import org.junit.Test

// unit tests for the add / edit form checks, these run on the computer, no phone needed
class CheckTest {

    @Test
    fun goodExercisePasses() {
        assertEquals("", checkExercise("Squat", "3", "10", "60"))
    }

    @Test
    fun exerciseWithNoNameFails() {
        assertEquals("Please enter the exercise name", checkExercise("", "3", "10", "60"))
    }

    @Test
    fun lettersInsteadOfNumbersFail() {
        assertEquals("Sets, reps and kg must be numbers", checkExercise("Squat", "three", "10", "60"))
    }

    @Test
    fun zeroSetsFails() {
        assertEquals("Sets and reps must be more than 0", checkExercise("Squat", "0", "10", "60"))
    }

    @Test
    fun negativeWeightFails() {
        assertEquals("kg can't be less than 0", checkExercise("Squat", "3", "10", "-5"))
    }

    @Test
    fun bodyweightExerciseWithZeroKgPasses() {
        assertEquals("", checkExercise("Push Up", "3", "15", "0"))
    }

    @Test
    fun workoutWithNoNameFails() {
        assertEquals("Please enter a workout name", checkWorkout("", 2))
    }

    @Test
    fun workoutWithNoExercisesFails() {
        assertEquals("Please add at least one exercise", checkWorkout("Leg Day", 0))
    }

    @Test
    fun goodWorkoutPasses() {
        assertEquals("", checkWorkout("Leg Day", 3))
    }
}
