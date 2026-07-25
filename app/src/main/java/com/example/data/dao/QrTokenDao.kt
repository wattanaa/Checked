package com.example.data.dao

import androidx.room.*
import com.example.data.entity.QrTokenEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QrTokenDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertToken(qrToken: QrTokenEntity)

    @Query("SELECT * FROM qr_tokens WHERE token = :token LIMIT 1")
    suspend fun getTokenByValue(token: String): QrTokenEntity?

    @Query("SELECT * FROM qr_tokens WHERE eventId = :eventId ORDER BY issuedAt DESC LIMIT 1")
    fun getLatestTokenForEvent(eventId: String): Flow<QrTokenEntity?>

    @Query("UPDATE qr_tokens SET isUsed = 1 WHERE token = :token")
    suspend fun markTokenAsUsed(token: String)

    @Query("DELETE FROM qr_tokens WHERE expireAt < :currentTime")
    suspend fun purgeExpiredTokens(currentTime: Long)
}
