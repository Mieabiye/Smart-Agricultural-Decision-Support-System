package com.mieabiye.georgesmartagriculturaldss.data

import com.mieabiye.georgesmartagriculturaldss.data.database.AppDatabase
import com.mieabiye.georgesmartagriculturaldss.data.entity.CropActivityTemplate

object CropScheduleInitializer {

    suspend fun initialize(database: AppDatabase) {

        val crops = database.cropDao().getAllCrops()

        val templates = mapOf(
            "Maize" to listOf(
                "Planting" to 0,
                "Germination check" to 7,
                "Weed control" to 21,
                "Fertilizer application" to 30,
                "Growth inspection" to 45,
                "Harvest preparation" to 90
            ),

            "Wheat" to listOf(
                "Planting" to 0,
                "Germination check" to 10,
                "Weed control" to 25,
                "Fertilizer application" to 35,
                "Growth inspection" to 60,
                "Harvest preparation" to 120
            ),

            "Potatoes" to listOf(
                "Planting" to 0,
                "Germination check" to 14,
                "Weed control" to 28,
                "Earthing up" to 40,
                "Growth inspection" to 65,
                "Harvest preparation" to 100
            )
        )

        crops.forEach { crop ->

            val existingTemplates =
                database.cropActivityTemplateDao()
                    .getTemplatesForCrop(crop.cropId)

            if (existingTemplates.isEmpty()) {

                val cropTemplates = templates[crop.cropName] ?: emptyList()

                cropTemplates.forEach { activity ->

                    database.cropActivityTemplateDao().insertTemplate(
                        CropActivityTemplate(
                            cropId = crop.cropId,
                            activityName = activity.first,
                            intervalDays = activity.second,
                            templateType = "STANDARD"
                        )
                    )
                }
            }
        }
    }
}