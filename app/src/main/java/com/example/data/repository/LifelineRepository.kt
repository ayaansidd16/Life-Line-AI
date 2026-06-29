package com.example.data.repository

import com.example.data.database.AppDao
import com.example.data.database.EmergencySession
import com.example.data.database.TimelineEvent
import com.example.data.database.UserProfile
import com.example.data.database.Medicine
import com.example.data.database.MedicineLog
import kotlinx.coroutines.flow.Flow

class LifelineRepository(private val appDao: AppDao) {

    val userProfile: Flow<UserProfile?> = appDao.getUserProfileFlow()
    val timelineEvents: Flow<List<TimelineEvent>> = appDao.getAllTimelineEventsFlow()
    val sessions: Flow<List<EmergencySession>> = appDao.getAllSessionsFlow()
    val medicines: Flow<List<Medicine>> = appDao.getAllMedicinesFlow()
    val medicineLogs: Flow<List<MedicineLog>> = appDao.getAllMedicineLogsFlow()

    suspend fun getUserProfileDirect(): UserProfile? {
        return appDao.getUserProfileDirect()
    }

    suspend fun insertOrUpdateProfile(profile: UserProfile) {
        appDao.insertOrUpdateProfile(profile)
    }

    suspend fun insertTimelineEvent(description: String, type: String) {
        val event = TimelineEvent(
            eventDescription = description,
            eventType = type
        )
        appDao.insertTimelineEvent(event)
    }

    suspend fun clearTimeline() {
        appDao.clearTimeline()
    }

    suspend fun insertSession(session: EmergencySession) {
        appDao.insertSession(session)
    }

    suspend fun getSessionById(id: Long): EmergencySession? {
        return appDao.getSessionById(id)
    }

    suspend fun insertMedicine(medicine: Medicine): Long {
        return appDao.insertMedicine(medicine)
    }

    suspend fun updateMedicine(medicine: Medicine) {
        appDao.updateMedicine(medicine)
    }

    suspend fun getMedicineById(id: Long): Medicine? {
        return appDao.getMedicineById(id)
    }

    suspend fun deleteMedicineById(id: Long) {
        appDao.deleteMedicineById(id)
    }

    suspend fun insertMedicineLog(log: MedicineLog): Long {
        return appDao.insertMedicineLog(log)
    }

    suspend fun clearMedicineLogs() {
        appDao.clearMedicineLogs()
    }
}
