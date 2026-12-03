package com.peplog.app.core.database

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.peplog.app.core.database.di.DatabaseModule
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecordMigrationTest {
    @get:Rule val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), PepLogDatabase::class.java, emptyList(), FrameworkSQLiteOpenHelperFactory())
    @Test fun migrationSevenToEightPreservesDoseAndInventory() {
        helper.createDatabase("migration-records", 7).apply {
            execSQL("INSERT INTO peptide (id,name,category,is_bookmarked) VALUES ('p','Saved name','Custom',0)")
            execSQL("INSERT INTO protocol (id,name,status,created_at,updated_at) VALUES ('r','Saved plan','ACTIVE',0,0)")
            execSQL("INSERT INTO protocol_compound (id,protocol_id,peptide_id,dose_amount,dose_unit,frequency_type,time_of_day,admin_route,titration_enabled,is_active) VALUES ('c','r','p',1,'MG','DAILY','08:00','SUBQ',0,1)")
            execSQL("INSERT INTO dose_log (id,protocol_compound_id,scheduled_time,actual_time,dose_amount,dose_unit,status,created_at) VALUES ('d','c',1000,1000,1,'MG','TAKEN',1000)")
            execSQL("INSERT INTO inventory_item (id,peptide_id,vial_strength_mg,quantity,is_reconstituted,remaining_volume_ml,status) VALUES ('v','p',5,1,1,1.2,'IN_USE')")
            close()
        }
        helper.runMigrationsAndValidate("migration-records", 8, true, DatabaseModule.MIGRATION_7_8).apply {
            query("SELECT status FROM dose_log WHERE id='d'").use { assertTrue(it.moveToFirst()); assertEquals("TAKEN", it.getString(0)) }
            query("SELECT remaining_volume_ml FROM inventory_item WHERE id='v'").use { assertTrue(it.moveToFirst()); assertEquals(1.2, it.getDouble(0), 0.0) }
            query("SELECT COUNT(*) FROM dose_inventory_change").use { it.moveToFirst(); assertEquals(0, it.getInt(0)) }
            close()
        }
    }
}
