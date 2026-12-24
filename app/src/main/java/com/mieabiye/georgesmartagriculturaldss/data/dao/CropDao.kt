package com.mieabiye.georgesmartagriculturaldss.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.mieabiye.georgesmartagriculturaldss.data.entity.Crop

@Dao
interface CropDao {

    @Insert
    suspend fun insertCrop(crop: Crop): Long

    @Update
    suspend fun updateCrop(crop: Crop)

    @Delete
    suspend fun deleteCrop(crop: Crop)

    @Query("SELECT * FROM crops ORDER BY cropName ASC")
    suspend fun getAllCrops(): List<Crop>

    @Query("SELECT * FROM crops WHERE cropId = :cropId")
    suspend fun getCropById(cropId: Int): Crop?
}