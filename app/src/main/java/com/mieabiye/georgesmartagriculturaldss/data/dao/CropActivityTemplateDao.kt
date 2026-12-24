package com.mieabiye.georgesmartagriculturaldss.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.mieabiye.georgesmartagriculturaldss.data.entity.CropActivityTemplate

@Dao
interface CropActivityTemplateDao {

    @Insert
    suspend fun insertTemplate(template: CropActivityTemplate): Long

    @Update
    suspend fun updateTemplate(template: CropActivityTemplate)

    @Delete
    suspend fun deleteTemplate(template: CropActivityTemplate)

    @Query(
        "SELECT * FROM crop_activity_templates WHERE cropId = :cropId ORDER BY intervalDays ASC"
    )
    suspend fun getTemplatesForCrop(cropId: Int): List<CropActivityTemplate>

    @Query("SELECT * FROM crop_activity_templates ORDER BY activityName ASC")
    suspend fun getAllTemplates(): List<CropActivityTemplate>
}