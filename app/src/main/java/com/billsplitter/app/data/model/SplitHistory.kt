package com.billsplitter.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "split_history")
data class SplitHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val totalAmount: Double,
    val taxRate: Double,
    val tipPercentage: Double,
    val numberOfPeople: Int,
    val splitsJson: String,
    val currency: String,
    val timestamp: Long = System.currentTimeMillis()
)