package com.example.smssyncv2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "endpoints")
data class Endpoint(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val url: String,
    val isEnabled: Boolean = true
)