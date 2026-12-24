package com.mieabiye.georgesmartagriculturaldss.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "price_entries")
data class PriceEntry(

    @PrimaryKey(autoGenerate = true)
    val priceId: Int = 0,

    val productName: String,

    val priceMinor: Long,

    val unit: String,

    val currency: String = "RUB",

    val sourceName: String = "",

    val recordedAt: Long = System.currentTimeMillis()

)