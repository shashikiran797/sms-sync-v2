package com.example.smssyncv2.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SmsLogDao {
    @Query("SELECT * FROM sms_logs ORDER BY timestamp DESC LIMIT 50")
    fun getSmsLogs(): Flow<List<SmsLog>>

    @Insert
    suspend fun insertSmsLog(smsLog: SmsLog): Long

    @Update
    suspend fun updateSmsLog(smsLog: SmsLog)
}