package ie.atu.gymtracker

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Update
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow
import java.io.Serializable

// ---------- TABLES ----------

@Entity(tableName = "workouts")
data class Workout(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val photo: String = "" // path to the progress photo, empty if there isn't one
)

// Serializable so a list of these can be saved when the phone rotates
@Entity(tableName = "exercises")
data class Exercise(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val workoutId: Int, // which workout this exercise belongs to
    val name: String,
    val sets: Int,
    val reps: Int,
    val weight: Int
) : Serializable

@Entity(tableName = "sessions")
data class Session(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val workoutName: String,
    val date: String,
    val done: Int,
    val total: Int
)

// a workout together with its exercises, Room fills the list in for us
data class WorkoutWithExercises(
    @Embedded val workout: Workout,
    @Relation(parentColumn = "id", entityColumn = "workoutId")
    val exercises: List<Exercise>
)

// ---------- DAO ----------

@Dao
interface GymDao {

    // READ - these are Flows so the screens update by themselves when data changes
    @Transaction
    @Query("SELECT * FROM workouts ORDER BY id DESC")
    fun getWorkouts(): Flow<List<WorkoutWithExercises>>

    @Query("SELECT * FROM sessions ORDER BY id DESC")
    fun getSessions(): Flow<List<Session>>

    // used by the reminder worker to see if you trained today
    @Query("SELECT COUNT(*) FROM sessions WHERE date = :date")
    suspend fun countSessionsOn(date: String): Int

    // CREATE
    @Insert
    suspend fun addWorkout(workout: Workout): Long

    @Insert
    suspend fun addExercises(exercises: List<Exercise>)

    @Insert
    suspend fun addSession(session: Session)

    // UPDATE
    @Update
    suspend fun updateWorkout(workout: Workout)

    // DELETE
    @Delete
    suspend fun deleteWorkout(workout: Workout)

    @Query("DELETE FROM exercises WHERE workoutId = :workoutId")
    suspend fun deleteExercises(workoutId: Int)
}

// ---------- DATABASE ----------

@Database(entities = [Workout::class, Exercise::class, Session::class], version = 1, exportSchema = false)
abstract class GymDatabase : RoomDatabase() {

    abstract fun gymDao(): GymDao

    companion object {
        private var instance: GymDatabase? = null

        // only ever make one database for the whole app
        @Synchronized
        fun get(context: Context): GymDatabase {
            if (instance == null) {
                instance = Room.databaseBuilder(context.applicationContext, GymDatabase::class.java, "gym.db")
                    .addCallback(StarterData)
                    .build()
            }
            return instance!!
        }
    }
}

// runs once, the first time the database is made, so the app isn't empty on first open
object StarterData : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        db.execSQL("INSERT INTO workouts (id, name, photo) VALUES (1, 'Leg Day', '')")
        db.execSQL("INSERT INTO workouts (id, name, photo) VALUES (2, 'Pull Day', '')")
        db.execSQL("INSERT INTO workouts (id, name, photo) VALUES (3, 'Push Day', '')")

        db.execSQL("INSERT INTO exercises (workoutId, name, sets, reps, weight) VALUES (1, 'Squat', 3, 8, 80)")
        db.execSQL("INSERT INTO exercises (workoutId, name, sets, reps, weight) VALUES (1, 'Leg Press', 3, 10, 120)")
        db.execSQL("INSERT INTO exercises (workoutId, name, sets, reps, weight) VALUES (1, 'Calf Raise', 3, 15, 40)")

        db.execSQL("INSERT INTO exercises (workoutId, name, sets, reps, weight) VALUES (2, 'Lat Pulldown', 3, 10, 50)")
        db.execSQL("INSERT INTO exercises (workoutId, name, sets, reps, weight) VALUES (2, 'Seated Row', 3, 10, 45)")
        db.execSQL("INSERT INTO exercises (workoutId, name, sets, reps, weight) VALUES (2, 'Bicep Curl', 3, 12, 12)")

        db.execSQL("INSERT INTO exercises (workoutId, name, sets, reps, weight) VALUES (3, 'Bench Press', 3, 10, 60)")
        db.execSQL("INSERT INTO exercises (workoutId, name, sets, reps, weight) VALUES (3, 'Shoulder Press', 3, 10, 30)")
        db.execSQL("INSERT INTO exercises (workoutId, name, sets, reps, weight) VALUES (3, 'Tricep Pushdown', 3, 12, 25)")
    }
}
