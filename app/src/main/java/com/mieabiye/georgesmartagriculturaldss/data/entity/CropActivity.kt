package com.mieabiye.georgesmartagriculturaldss.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "crop_activities",
    foreignKeys = [
        ForeignKey(
            entity = CropPlan::class,
            parentColumns = ["planId"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("planId")]
)
data class CropActivity(

    @PrimaryKey(autoGenerate = true)
    val activityId: Int = 0,

    val planId: Int,

    val activityName: String,

    val intervalDays: Int,

    val scheduledDate: Long,

    val isCompleted: Boolean = false

)