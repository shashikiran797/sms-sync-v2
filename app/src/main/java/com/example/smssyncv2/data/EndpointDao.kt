package com.example.smssyncv2.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EndpointDao {
    @Query("SELECT * FROM endpoints")
    fun getAllEndpoints(): Flow<List<Endpoint>>

    @Insert
    suspend fun insertEndpoint(endpoint: Endpoint)

    @Update
    suspend fun updateEndpoint(endpoint: Endpoint)

    @Query("DELETE FROM endpoints WHERE id = :endpointId")
    suspend fun deleteEndpoint(endpointId: Int)
}