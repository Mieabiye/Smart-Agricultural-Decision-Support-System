package com.mieabiye.georgesmartagriculturaldss.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.mieabiye.georgesmartagriculturaldss.data.dao.CropDao
import com.mieabiye.georgesmartagriculturaldss.data.dao.CropActivityTemplateDao
import com.mieabiye.georgesmartagriculturaldss.data.dao.CropPlanDao
import com.mieabiye.georgesmartagriculturaldss.data.dao.CropActivityDao
import com.mieabiye.georgesmartagriculturaldss.data.dao.FarmRecordDao
import com.mieabiye.georgesmartagriculturaldss.data.dao.PriceEntryDao
import com.mieabiye.georgesmartagriculturaldss.data.dao.ProductListingDao
import com.mieabiye.georgesmartagriculturaldss.data.entity.Crop
import com.mieabiye.georgesmartagriculturaldss.data.entity.CropActivityTemplate
import com.mieabiye.georgesmartagriculturaldss.data.entity.CropPlan
import com.mieabiye.georgesmartagriculturaldss.data.entity.CropActivity
import com.mieabiye.georgesmartagriculturaldss.data.entity.FarmRecord
import com.mieabiye.georgesmartagriculturaldss.data.entity.PriceEntry
import com.mieabiye.georgesmartagriculturaldss.data.entity.ProductListing

@Database(
    entities = [
        Crop::class,
        CropActivityTemplate::class,
        CropPlan::class,
        CropActivity::class,
        FarmRecord::class,
        PriceEntry::class,
        ProductListing::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun cropDao(): CropDao

    abstract fun cropActivityTemplateDao(): CropActivityTemplateDao

    abstract fun cropPlanDao(): CropPlanDao

    abstract fun cropActivityDao(): CropActivityDao

    abstract fun farmRecordDao(): FarmRecordDao

    abstract fun priceEntryDao(): PriceEntryDao

    abstract fun productListingDao(): ProductListingDao
}