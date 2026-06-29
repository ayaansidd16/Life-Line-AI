package com.example.data.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity

class MedicineAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val medName = intent.getStringExtra("EXTRA_MED_NAME") ?: "Medicine"
        val medDosage = intent.getStringExtra("EXTRA_MED_DOSAGE") ?: ""
        val medInstructions = intent.getStringExtra("EXTRA_MED_INSTRUCTIONS") ?: ""
        val medId = intent.getLongExtra("EXTRA_MED_ID", 0L)

        Log.d("MedicineAlarmReceiver", "Received alarm for $medName (dosage: $medDosage)")

        showNotification(context, medId, medName, medDosage, medInstructions)
    }

    private fun showNotification(
        context: Context,
        medId: Long,
        name: String,
        dosage: String,
        instructions: String
    ) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "medicine_reminders"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Medicine Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for scheduled medicine times"
                enableLights(true)
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("NAV_TO_MEDICINE", true)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            medId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val descriptionText = if (instructions.isNotBlank()) {
            "Time for $dosage of $name. Note: $instructions"
        } else {
            "Time to take your $dosage of $name."
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Medicine Reminder 💊")
            .setContentText(descriptionText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(descriptionText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        notificationManager.notify(medId.toInt() + 1000, notification)
    }
}
