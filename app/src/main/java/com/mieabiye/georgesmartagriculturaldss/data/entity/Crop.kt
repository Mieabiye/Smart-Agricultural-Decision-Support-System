package com.mieabiye.georgesmartagriculturaldss.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "crops")
data class Crop(

    @PrimaryKey(autoGenerate = true)
    val cropId: Int = 0,

    val cropName: String,

    val cropType: String,

    val isCustom: Boolean = false

)