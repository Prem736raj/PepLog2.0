package com.peplog.app.core.database.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.peplog.app.core.database.PepLogDatabase
import com.peplog.app.core.database.dao.AnalyticsDao
import com.peplog.app.core.database.dao.InventoryDao
import com.peplog.app.core.database.dao.LogDao
import com.peplog.app.core.database.dao.PeptideDao
import com.peplog.app.core.database.dao.ProtocolDao
import com.peplog.app.core.database.repository.AnalyticsRepositoryImpl
import com.peplog.app.core.database.repository.InventoryRepositoryImpl
import com.peplog.app.core.database.repository.LogRepositoryImpl
import com.peplog.app.core.database.repository.PeptideRepositoryImpl
import com.peplog.app.core.database.repository.ProtocolRepositoryImpl
import com.peplog.app.core.model.repository.AnalyticsRepository
import com.peplog.app.core.model.repository.InventoryRepository
import com.peplog.app.core.model.repository.LogRepository
import com.peplog.app.core.model.repository.PeptideRepository
import com.peplog.app.core.model.repository.ProtocolRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt Dependency Injection module for the data and storage layer.
 * Configures database builder and binds repository implementations.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class DatabaseModule {

    @Binds
    @Singleton
    abstract fun bindPeptideRepository(impl: PeptideRepositoryImpl): PeptideRepository

    @Binds
    @Singleton
    abstract fun bindProtocolRepository(impl: ProtocolRepositoryImpl): ProtocolRepository

    @Binds
    @Singleton
    abstract fun bindInventoryRepository(impl: InventoryRepositoryImpl): InventoryRepository

    @Binds
    @Singleton
    abstract fun bindLogRepository(impl: LogRepositoryImpl): LogRepository

    @Binds
    @Singleton
    abstract fun bindAnalyticsRepository(impl: AnalyticsRepositoryImpl): AnalyticsRepository

    companion object {

        @Provides
        @Singleton
        fun provideDatabase(
            @ApplicationContext context: Context
        ): PepLogDatabase {
            return Room.databaseBuilder(
                context,
                PepLogDatabase::class.java,
                "peplog.db"
            )
            .addMigrations(MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
            // NOTE: Do NOT use fallbackToDestructiveMigration() in production.
            // Any future schema changes must use explicit Migration objects
            // to preserve user data. See Room migration docs:
            // https://developer.android.com/training/data-storage/room/migrating-db-versions
            .build()
        }

        @Provides
        fun providePeptideDao(db: PepLogDatabase): PeptideDao = db.peptideDao()

        @Provides
        fun provideProtocolDao(db: PepLogDatabase): ProtocolDao = db.protocolDao()

        @Provides
        fun provideInventoryDao(db: PepLogDatabase): InventoryDao = db.inventoryDao()

        @Provides
        fun provideLogDao(db: PepLogDatabase): LogDao = db.logDao()

        @Provides
        fun provideAnalyticsDao(db: PepLogDatabase): AnalyticsDao = db.analyticsDao()

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS dose_inventory_change (dose_id TEXT NOT NULL, vial_id TEXT NOT NULL, volume_ml REAL NOT NULL, concentration_mg_ml REAL NOT NULL, PRIMARY KEY(dose_id), FOREIGN KEY(dose_id) REFERENCES dose_log(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                db.execSQL("CREATE TABLE IF NOT EXISTS dose_schedule_exclusion (compound_id TEXT NOT NULL, scheduled_time INTEGER NOT NULL, PRIMARY KEY(compound_id, scheduled_time), FOREIGN KEY(compound_id) REFERENCES protocol_compound(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    UPDATE peptide SET category = 'Personal record', description = NULL, half_life_hours = NULL,
                    half_life_display = NULL, admin_route = NULL, typical_frequency = NULL,
                    typical_dose_range = NULL, storage_info = NULL, side_effects = NULL,
                    synergies = NULL, contraindications = NULL, tags = NULL, aliases = NULL,
                    mechanism_of_action = NULL, legal_status = NULL, research_evidence = NULL,
                    peptide_class = NULL, cycle_recommendation = NULL, onset_days = NULL
                    WHERE id NOT LIKE 'custom-%'
                """.trimIndent())
            }
        }

        /** Removes the obsolete local device table without touching user records. */
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS device_info")
            }
        }

        /** Renames the inventory timestamp while preserving every stored vial record. */
        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `inventory_item_new` (
                        `id` TEXT NOT NULL,
                        `peptide_id` TEXT NOT NULL,
                        `vendor` TEXT,
                        `batch_number` TEXT,
                        `acquired_date` INTEGER,
                        `vial_strength_mg` REAL NOT NULL,
                        `quantity` INTEGER NOT NULL,
                        `storage_location` TEXT,
                        `is_reconstituted` INTEGER NOT NULL,
                        `reconstitution_date` INTEGER,
                        `bac_water_ml` REAL,
                        `concentration_mg_ml` REAL,
                        `expiration_date` INTEGER,
                        `remaining_volume_ml` REAL,
                        `notes` TEXT,
                        `status` TEXT NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`peptide_id`) REFERENCES `peptide`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `inventory_item_new` (
                        `id`, `peptide_id`, `vendor`, `batch_number`, `acquired_date`,
                        `vial_strength_mg`, `quantity`, `storage_location`, `is_reconstituted`,
                        `reconstitution_date`, `bac_water_ml`, `concentration_mg_ml`,
                        `expiration_date`, `remaining_volume_ml`, `notes`, `status`
                    )
                    SELECT
                        `id`, `peptide_id`, `vendor`, `batch_number`, `purchase_date`,
                        `vial_strength_mg`, `quantity`, `storage_location`, `is_reconstituted`,
                        `reconstitution_date`, `bac_water_ml`, `concentration_mg_ml`,
                        `expiration_date`, `remaining_volume_ml`, `notes`, `status`
                    FROM `inventory_item`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `inventory_item`")
                db.execSQL("ALTER TABLE `inventory_item_new` RENAME TO `inventory_item`")
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_inventory_item_peptide_id` ON `inventory_item` (`peptide_id`)"
                )
            }
        }
    }
}
