package com.example.data.dao

import androidx.room.*
import com.example.data.entity.EventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Query("SELECT * FROM events ORDER BY startTime DESC")
    fun getAllEvents(): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE id = :id LIMIT 1")
    suspend fun getEventById(id: String): EventEntity?

    @Query("SELECT * FROM events WHERE status = 'ACTIVE' ORDER BY startTime DESC LIMIT 1")
    fun getActiveEvent(): Flow<EventEntity?>

    @Query("SELECT * FROM events WHERE status = 'ACTIVE' ORDER BY startTime DESC LIMIT 1")
    suspend fun getActiveEventSync(): EventEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: EventEntity)

    @Update
    suspend fun updateEvent(event: EventEntity)

    @Query("UPDATE events SET status = 'COMPLETED' WHERE status = 'ACTIVE'")
    suspend fun deactivateAllEvents()

    @Query("UPDATE events SET status = :status WHERE id = :eventId")
    suspend fun setEventStatus(eventId: String, status: String)

    @Delete
    suspend fun deleteEvent(event: EventEntity)
}
