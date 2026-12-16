package ie.atu.gymtracker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.time.LocalDate

// runs in the background once a day
// if you haven't logged a session today it sends you a reminder notification
class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val dao = GymDatabase.get(applicationContext).gymDao()
        val today = LocalDate.now().toString()

        if (dao.countSessionsOn(today) > 0) {
            return Result.success(workDataOf("message" to "You already trained today, no reminder needed"))
        }

        return if (showNotification()) {
            Result.success(workDataOf("message" to "Reminder sent"))
        } else {
            Result.failure(workDataOf("message" to "Notifications are turned off for this app"))
        }
    }

    // gives back false if it wasn't allowed to show the notification
    private fun showNotification(): Boolean {
        val context = applicationContext

        // Android 13 and up needs permission to show notifications
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Android 8 and up needs a channel, making it again if it's already there does nothing
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("reminders", "Workout reminders", NotificationManager.IMPORTANCE_DEFAULT)
            manager.createNotificationChannel(channel)
        }

        // tapping the notification opens the app
        val intent = Intent(context, MainActivity::class.java)
        val openApp = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(context, "reminders")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Time to train!")
            .setContentText("You haven't logged a workout today")
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()

        manager.notify(1, notification)
        return true
    }
}
