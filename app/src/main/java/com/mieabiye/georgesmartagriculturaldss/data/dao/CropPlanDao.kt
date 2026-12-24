package com.mieabiye.georgesmartagriculturaldss.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.mieabiye.georgesmartagriculturaldss.data.entity.CropPlan

@Dao
interface CropPlanDao {

    @Insert
    suspend fun insertPlan(plan: CropPlan): Long

    @Update
    suspend fun updatePlan(plan: CropPlan)

    @Delete
    suspend fun deletePlan(plan: CropPlan)

    @Query("SELECT * FROM crop_plans ORDER BY plantingDate DESC")
    suspend fun getAllPlans(): List<CropPlan>

    @Query("SELECT * FROM crop_plans WHERE planId = :planId")
    suspend fun getPlanById(planId: Int): CropPlan?

    @Query("SELECT * FROM crop_plans WHERE cropId = :cropId ORDER BY plantingDate DESC")
    suspend fun getPlansForCrop(cropId: Int): List<CropPlan>
}