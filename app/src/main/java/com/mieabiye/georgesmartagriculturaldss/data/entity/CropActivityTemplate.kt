package com.mieabiye.georgesmartagriculturaldss.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "crop_activity_templates")
data class CropActivityTemplate(

    @PrimaryKey(autoGenerate = true)
    val templateId: Int = 0,

    val cropId: Int,

    val activityName: String,

    val intervalDays: Int,

    val templateType: String = "STANDARD"

)