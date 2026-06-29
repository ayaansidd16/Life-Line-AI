package com.example.data.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.data.database.Medicine
import com.example.data.database.MedicineLog
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class MedicineTrackerService private constructor(private val context: Context) {

    private var firestore: FirebaseFirestore? = null

    init {
        try {
            // Attempt to initialize Firestore.
            // If google-services.json is missing or Firebase is not initialized, this might throw.
            firestore = FirebaseFirestore.getInstance()
            Log.d("MedicineTrackerService", "Firestore initialized successfully.")
        } catch (e: Exception) {
            Log.w("MedicineTrackerService", "Could not initialize Firestore. Falling back to local-only mode.", e)
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: MedicineTrackerService? = null

        fun getInstance(context: Context): MedicineTrackerService {
            return INSTANCE ?: synchronized(this) {
                val instance = MedicineTrackerService(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }

    /**
     * Persist medicine to Firestore.
     * Since this is done in addition to Room persistence, we wrap in try-catch for robustness.
     */
    fun saveMedicineToFirestore(medicine: Medicine) {
        val db = firestore ?: return
        val medicineMap = hashMapOf(
            "id" to medicine.id,
            "name" to medicine.name,
            "dosage" to medicine.dosage,
            "instructions" to medicine.instructions,
            "reminderTimes" to medicine.reminderTimes,
            "scheduleType" to medicine.scheduleType,
            "scheduleDays" to medicine.scheduleDays,
            "isActive" to medicine.isActive,
            "createdAt" to medicine.createdAt
        )

        db.collection("medicines")
            .document(medicine.id.toString())
            .set(medicineMap)
            .addOnSuccessListener {
                Log.d("MedicineTrackerService", "Medicine successfully synced to Firestore: ${medicine.name}")
            }
            .addOnFailureListener { e ->
                Log.e("MedicineTrackerService", "Error syncing medicine to Firestore: ${medicine.name}", e)
            }
    }

    /**
     * Delete medicine from Firestore
     */
    fun deleteMedicineFromFirestore(medicineId: Long) {
        val db = firestore ?: return
        db.collection("medicines")
            .document(medicineId.toString())
            .delete()
            .addOnSuccessListener {
                Log.d("MedicineTrackerService", "Medicine deleted from Firestore: $medicineId")
            }
            .addOnFailureListener { e ->
                Log.e("MedicineTrackerService", "Error deleting medicine from Firestore: $medicineId", e)
            }
    }

    /**
     * Persist medicine log to Firestore
     */
    fun saveMedicineLogToFirestore(log: MedicineLog) {
        val db = firestore ?: return
        val logMap = hashMapOf(
            "id" to log.id,
            "medicineId" to log.medicineId,
            "medicineName" to log.medicineName,
            "dosage" to log.dosage,
            "scheduledTime" to log.scheduledTime,
            "status" to log.status,
            "timestamp" to log.timestamp
        )

        db.collection("medicine_logs")
            .document(log.id.toString())
            .set(logMap)
            .addOnSuccessListener {
                Log.d("MedicineTrackerService", "Medicine log synced to Firestore")
            }
            .addOnFailureListener { e ->
                Log.e("MedicineTrackerService", "Error syncing medicine log to Firestore", e)
            }
    }

    /**
     * Schedule local notifications for a medicine.
     * Takes times formatted as comma-separated HH:MM (e.g., "08:00,20:00")
     */
    fun scheduleMedicineAlarms(medicine: Medicine) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val times = medicine.reminderTimes.split(",").map { it.trim() }

        for ((index, timeStr) in times.withIndex()) {
            val parts = timeStr.split(":")
            if (parts.size != 2) continue

            val hour = parts[0].toIntOrNull() ?: continue
            val minute = parts[1].toIntOrNull() ?: continue

            val calendar = Calendar.getInstance().apply {
                timeInMillis = System.currentTimeMillis()
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)

                // If the time has already passed today, schedule for tomorrow
                if (before(Calendar.getInstance())) {
                    add(Calendar.DATE, 1)
                }
            }

            // Create a unique intent ID using medicine ID and index
            val intentId = (medicine.id.toInt() * 100) + index

            val intent = Intent(context, MedicineAlarmReceiver::class.java).apply {
                putExtra("EXTRA_MED_NAME", medicine.name)
                putExtra("EXTRA_MED_DOSAGE", medicine.dosage)
                putExtra("EXTRA_MED_INSTRUCTIONS", medicine.instructions)
                putExtra("EXTRA_MED_ID", medicine.id)
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                intentId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            try {
                // Use AlarmManager to schedule repeating alarm daily
                alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    AlarmManager.INTERVAL_DAY,
                    pendingIntent
                )
                Log.d("MedicineTrackerService", "Scheduled alarm for ${medicine.name} at ${timeStr} daily, IntentId: $intentId")
            } catch (e: SecurityException) {
                Log.e("MedicineTrackerService", "SecurityException scheduling exact alarm. Falling back to non-exact scheduling.", e)
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } catch (e: Exception) {
                Log.e("MedicineTrackerService", "Error scheduling alarm for ${medicine.name}", e)
            }
        }
    }

    /**
     * Cancel scheduled local alarms for a medicine.
     */
    fun cancelMedicineAlarms(medicine: Medicine) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val times = medicine.reminderTimes.split(",").map { it.trim() }

        for ((index, _) in times.withIndex()) {
            val intentId = (medicine.id.toInt() * 100) + index
            val intent = Intent(context, MedicineAlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                intentId,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )

            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
                Log.d("MedicineTrackerService", "Cancelled alarm for ${medicine.name}, IntentId: $intentId")
            }
        }
    }
}
