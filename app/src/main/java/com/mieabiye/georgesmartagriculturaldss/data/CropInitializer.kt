package com.mieabiye.georgesmartagriculturaldss.data

import com.mieabiye.georgesmartagriculturaldss.data.database.AppDatabase
import com.mieabiye.georgesmartagriculturaldss.data.entity.Crop

object CropInitializer {

    suspend fun initialize(database: AppDatabase) {

        val existingCrops = database.cropDao().getAllCrops()

        val predefinedCrops = listOf(
            Crop(
                cropName = "Maize",
                cropType = "Cereal"
            ),
            Crop(
                cropName = "Wheat",
                cropType = "Cereal"
            ),
            Crop(
                cropName = "Potatoes",
                cropType = "Root Crop"
            )
        )

        predefinedCrops.forEach { crop ->
            val alreadyExists = existingCrops.any {
                it.cropName.equals(crop.cropName, ignoreCase = true)
            }

            if (!alreadyExists) {
                database.cropDao().insertCrop(crop)
            }
        }
    }
}