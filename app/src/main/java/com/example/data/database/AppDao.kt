package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // User Profile
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfileFlow(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfileDirect(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfile)

    // Timeline Events
    @Query("SELECT * FROM timeline_events ORDER BY timestamp DESC")
    fun getAllTimelineEventsFlow(): Flow<List<TimelineEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimelineEvent(event: TimelineEvent)

    @Query("DELETE FROM timeline_events")
    suspend fun clearTimeline()

    // Emergency Sessions
    @Query("SELECT * FROM emergency_sessions ORDER BY timestamp DESC")
    fun getAllSessionsFlow(): Flow<List<EmergencySession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: EmergencySession)

    @Query("SELECT * FROM emergency_sessions WHERE id = :id LIMIT 1")
    suspend fun getSessionById(id: Long): EmergencySession?

    // Medicines
    @Query("SELECT * FROM medicines ORDER BY createdAt DESC")
    fun getAllMedicinesFlow(): Flow<List<Medicine>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: Medicine): Long

    @Update
    suspend fun updateMedicine(medicine: Medicine)

    @Query("SELECT * FROM medicines WHERE id = :id LIMIT 1")
    suspend fun getMedicineById(id: Long): Medicine?

    @Query("DELETE FROM medicines WHERE id = :id")
    suspend fun deleteMedicineById(id: Long)

    // Medicine Logs
    @Query("SELECT * FROM medicine_logs ORDER BY timestamp DESC")
    fun getAllMedicineLogsFlow(): Flow<List<MedicineLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicineLog(log: MedicineLog): Long

    @Query("DELETE FROM medicine_logs")
    suspend fun clearMedicineLogs()
}
