package com.example.data.dao

import androidx.room.*
import com.example.data.entity.CheckInEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CheckInDao {
    @Query("SELECT * FROM checkins ORDER BY checkinTime DESC")
    fun getAllCheckIns(): Flow<List<CheckInEntity>>

    @Query("SELECT * FROM checkins WHERE eventId = :eventId ORDER BY checkinTime DESC")
    fun getCheckInsForEvent(eventId: String): Flow<List<CheckInEntity>>

    @Query("SELECT * FROM checkins WHERE eventId = :eventId AND studentId = :studentId LIMIT 1")
    suspend fun getCheckInByStudentAndEvent(studentId: String, eventId: String): CheckInEntity?

    @Query("SELECT COUNT(*) FROM checkins WHERE eventId = :eventId")
    fun getCheckInCountForEvent(eventId: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckIn(checkIn: CheckInEntity)

    @Query("DELETE FROM checkins WHERE id = :checkInId")
    suspend fun deleteCheckInById(checkInId: String)

    @Query("SELECT * FROM checkins WHERE isSynced = 0")
    suspend fun getPendingUnsyncedCheckIns(): List<CheckInEntity>

    @Query("UPDATE checkins SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<String>)
}
