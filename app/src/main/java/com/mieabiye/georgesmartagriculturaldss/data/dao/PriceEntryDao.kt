package com.mieabiye.georgesmartagriculturaldss.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.mieabiye.georgesmartagriculturaldss.data.entity.PriceEntry

@Dao
interface PriceEntryDao {

    @Insert
    suspend fun insertPriceEntry(entry: PriceEntry): Long

    @Update
    suspend fun updatePriceEntry(entry: PriceEntry)

    @Delete
    suspend fun deletePriceEntry(entry: PriceEntry)

    @Query("SELECT * FROM price_entries ORDER BY recordedAt DESC")
    suspend fun getAllPriceEntries(): List<PriceEntry>

    @Query(
        """
        SELECT * FROM price_entries
        WHERE productName = :productName
        AND unit = :unit
        AND currency = :currency
        ORDER BY priceMinor ASC
        """
    )
    suspend fun getComparablePrices(
        productName: String,
        unit: String,
        currency: String
    ): List<PriceEntry>
}