package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1, // Only one profile row
    val name: String = "",
    val age: String = "",
    val bloodGroup: String = "",
    val allergies: String = "",
    val medicalConditions: String = "",
    val medications: String = "",
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = ""
)

@Entity(tableName = "timeline_events")
data class TimelineEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val eventDescription: String,
    val eventType: String // e.g., "START", "AI", "SOS", "HOSPITAL", "FIRST_AID", "SUMMARY"
)

@Entity(tableName = "emergency_sessions")
data class EmergencySession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val emergencyType: String,
    val symptoms: String,
    val severity: String, // RED/ORANGE/GREEN
    val firstAidProvided: String,
    val aiSummary: String,
    val rawConversationJson: String
)

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dosage: String,
    val instructions: String,
    val reminderTimes: String, // comma-separated e.g., "08:00,20:00"
    val scheduleType: String, // DAILY, WEEKLY, CUSTOM
    val scheduleDays: String = "", // e.g., "Mon,Tue,Wed" or days of week
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "medicine_logs")
data class MedicineLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicineId: Long,
    val medicineName: String,
    val dosage: String,
    val scheduledTime: String,
    val status: String, // TAKEN, MISSED
    val timestamp: Long = System.currentTimeMillis()
)

