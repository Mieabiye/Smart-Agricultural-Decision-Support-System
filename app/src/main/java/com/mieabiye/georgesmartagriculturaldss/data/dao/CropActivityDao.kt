package com.mieabiye.georgesmartagriculturaldss.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.mieabiye.georgesmartagriculturaldss.data.entity.CropActivity

@Dao
interface CropActivityDao {

    @Insert
    suspend fun insertActivity(activity: CropActivity): Long

    @Insert
    suspend fun insertActivities(activities: List<CropActivity>)

    @Update
    suspend fun updateActivity(activity: CropActivity)

    @Delete
    suspend fun deleteActivity(activity: CropActivity)

    @Query("""
        SELECT * FROM crop_activities
        WHERE planId = :planId
        ORDER BY scheduledDate ASC, intervalDays ASC, activityId ASC
    """)
    suspend fun getActivitiesForPlan(planId: Int): List<CropActivity>

    @Query("""
        UPDATE crop_activities
        SET isCompleted = :completed
        WHERE activityId = :activityId
    """)
    suspend fun updateCompletionStatus(
        activityId: Int,
        completed: Boolean
    )

    @Query("""
        SELECT * FROM crop_activities
        WHERE activityId = :activityId
        LIMIT 1
    """)
    suspend fun getActivityById(activityId: Int): CropActivity?

    @Query("""
        SELECT * FROM crop_activities
        WHERE planId = :planId
        AND (
            intervalDays < :intervalDays
            OR (
                intervalDays = :intervalDays
                AND activityId < :activityId
            )
        )
        AND isCompleted = 0
        ORDER BY intervalDays ASC, activityId ASC
    """)
    suspend fun getIncompleteEarlierActivities(
        planId: Int,
        intervalDays: Int,
        activityId: Int
    ): List<CropActivity>
}