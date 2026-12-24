package com.mieabiye.georgesmartagriculturaldss.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "product_listings")
data class ProductListing(

    @PrimaryKey(autoGenerate = true)
    val listingId: Int = 0,

    val productName: String,

    val description: String,

    val quantity: Double,

    val unit: String,

    val priceMinor: Long,

    val currency: String = "RUB",

    val category: String,

    val createdAt: Long = System.currentTimeMillis()

)