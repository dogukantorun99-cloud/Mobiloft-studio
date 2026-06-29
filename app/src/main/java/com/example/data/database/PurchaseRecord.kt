package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "purchase_history")
data class PurchaseRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val packageName: String,
    val price: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "SUCCESS"
)
