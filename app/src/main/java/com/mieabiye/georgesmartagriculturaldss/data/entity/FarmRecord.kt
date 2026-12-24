package com.mieabiye.georgesmartagriculturaldss.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "farm_records")
data class FarmRecord(
    @PrimaryKey(autoGenerate = true)
    val recordId: Int = 0,
    val recordType: String,
    val description: String,
    val amountMinor: Long,
    val currency: String = "RUB",
    val recordDate: Long,
    val quantity: Double = 1.0,
    val unit: String = "unit",
    val rateMinor: Long = 0L,
    val details: String = "",
    val createdAt: Long = System.currentTimeMillis()
)