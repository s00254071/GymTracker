package ie.atu.gymtracker

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// Compose UI tests, these open the real app on the emulator and tap through it
@RunWith(AndroidJUnit4::class)
class GymUiTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun savingWithNoNameShowsError() {
        rule.onNodeWithText("Workouts").performClick()
        rule.onNodeWithText("Add Workout").performClick()
        rule.onNodeWithText("Save").performClick()

        rule.onNodeWithText("Please enter a workout name").assertIsDisplayed()
    }

    @Test
    fun addedWorkoutShowsInList() {
        rule.onNodeWithText("Workouts").performClick()
        rule.onNodeWithText("Add Workout").performClick()

        rule.onNodeWithText("Workout name").performTextInput("Test Day")
        rule.onNodeWithText("Exercise name").performTextInput("Plank")
        rule.onNodeWithText("Sets").performTextInput("3")
        rule.onNodeWithText("Reps").performTextInput("1")
        rule.onNodeWithText("kg").performTextInput("0")
        rule.onNodeWithText("+ Add Exercise").performClick()
        rule.onNodeWithText("Save").performClick()

        // saving happens in the background so wait for it to show up
        rule.waitUntil(5000) {
            rule.onAllNodesWithText("Test Day").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onAllNodesWithText("Test Day").onFirst().assertIsDisplayed()
    }
}
