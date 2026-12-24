package com.mieabiye.georgesmartagriculturaldss

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mieabiye.georgesmartagriculturaldss.data.database.AppDatabase
import com.mieabiye.georgesmartagriculturaldss.data.entity.Crop
import com.mieabiye.georgesmartagriculturaldss.data.entity.FarmRecord
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseTest {

    private lateinit var database: AppDatabase

    @Before
    fun createDatabase() {
        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        database = Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertAndRetrieveCrop() = runBlocking {

        val crop = Crop(
            cropName = "Maize",
            cropType = "Cereal"
        )

        val cropId = database.cropDao().insertCrop(crop)

        val retrievedCrop =
            database.cropDao().getCropById(cropId.toInt())

        assertNotNull(retrievedCrop)
        assertEquals("Maize", retrievedCrop?.cropName)
        assertEquals("Cereal", retrievedCrop?.cropType)
    }

    @Test
    fun insertAndRetrieveFarmRecord() = runBlocking {

        val record = FarmRecord(
            recordType = "INCOME",
            description = "Maize sales",
            amountMinor = 2500000L,
            currency = "RUB",
            recordDate = System.currentTimeMillis()
        )

        database.farmRecordDao().insertRecord(record)

        val records = database.farmRecordDao().getAllRecords()

        assertEquals(1, records.size)
        assertEquals("INCOME", records[0].recordType)
        assertEquals("Maize sales", records[0].description)
        assertEquals(2500000L, records[0].amountMinor)
    }
}