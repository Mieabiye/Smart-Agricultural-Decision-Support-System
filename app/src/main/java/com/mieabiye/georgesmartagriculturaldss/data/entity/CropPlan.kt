package com.mieabiye.georgesmartagriculturaldss.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "crop_plans",
    foreignKeys = [
        ForeignKey(
            entity = Crop::class,
            parentColumns = ["cropId"],
            childColumns = ["cropId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("cropId")]
)
data class CropPlan(

    @PrimaryKey(autoGenerate = true)
    val planId: Int = 0,

    val cropId: Int,

    val plantingDate: Long,

    val planName: String = "",

    val plantCount: Int = 0,

    val expectedYieldPerPlantKg: Double = 0.0,

    val createdAt: Long = System.currentTimeMillis()

)