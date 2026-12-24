package com.mieabiye.georgesmartagriculturaldss.data.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {

    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL(
            """
            ALTER TABLE crop_plans
            ADD COLUMN plantCount INTEGER NOT NULL DEFAULT 0
            """.trimIndent()
        )

        db.execSQL(
            """
            ALTER TABLE crop_plans
            ADD COLUMN expectedYieldPerPlantKg REAL NOT NULL DEFAULT 0.0
            """.trimIndent()
        )
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {

    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL(
            """
            ALTER TABLE farm_records
            ADD COLUMN quantity REAL NOT NULL DEFAULT 1.0
            """.trimIndent()
        )

        db.execSQL(
            """
            ALTER TABLE farm_records
            ADD COLUMN unit TEXT NOT NULL DEFAULT 'unit'
            """.trimIndent()
        )

        db.execSQL(
            """
            ALTER TABLE farm_records
            ADD COLUMN rateMinor INTEGER NOT NULL DEFAULT 0
            """.trimIndent()
        )
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            ALTER TABLE farm_records
            ADD COLUMN details TEXT NOT NULL DEFAULT ''
        """.trimIndent())
    }
}