package ie.atu.gymtracker

// checks for the add / edit form
// they give back an error message, or "" if everything is ok
// kept out of the screen so they can be unit tested

fun checkExercise(name: String, sets: String, reps: String, weight: String): String {
    if (name.isBlank()) {
        return "Please enter the exercise name"
    }

    val s = sets.toIntOrNull()
    val r = reps.toIntOrNull()
    val w = weight.toIntOrNull()

    if (s == null || r == null || w == null) {
        return "Sets, reps and kg must be numbers"
    }
    if (s <= 0 || r <= 0) {
        return "Sets and reps must be more than 0"
    }
    if (w < 0) {
        return "kg can't be less than 0"
    }
    return ""
}

fun checkWorkout(name: String, exerciseCount: Int): String {
    if (name.isBlank()) {
        return "Please enter a workout name"
    }
    if (exerciseCount == 0) {
        return "Please add at least one exercise"
    }
    return ""
}
