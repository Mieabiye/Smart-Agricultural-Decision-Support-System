package com.mieabiye.georgesmartagriculturaldss.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.mieabiye.georgesmartagriculturaldss.data.entity.FarmRecord

@Dao
interface FarmRecordDao {

    @Insert
    suspend fun insertRecord(record: FarmRecord): Long

    @Update
    suspend fun updateRecord(record: FarmRecord)

    @Delete
    suspend fun deleteRecord(record: FarmRecord)

    @Query("SELECT * FROM farm_records ORDER BY recordDate DESC")
    suspend fun getAllRecords(): List<FarmRecord>

    @Query("SELECT * FROM farm_records WHERE recordType = :recordType ORDER BY recordDate DESC")
    suspend fun getRecordsByType(recordType: String): List<FarmRecord>

    @Query("SELECT SUM(amountMinor) FROM farm_records WHERE recordType = :recordType")
    suspend fun getTotalByType(recordType: String): Long?
}