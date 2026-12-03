package com.peplog.app.core.database.dao

import androidx.room.Dao
import androidx.room.Upsert
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.peplog.app.core.database.entity.PeptideEntity
import kotlinx.coroutines.flow.Flow

/**
 * Stored user names and legacy names referenced by records and backups.
 */
@Dao
interface PeptideDao {
    @Query("SELECT * FROM peptide ORDER BY name ASC")
    fun getAllPeptides(): Flow<List<PeptideEntity>>

    @Upsert
    suspend fun insertAll(peptides: List<PeptideEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissing(peptides: List<PeptideEntity>)

    /** Removes only user-created catalog entries; legacy names remain available for old records. */
    @Query("DELETE FROM peptide WHERE id LIKE 'custom-%'")
    suspend fun deleteCustomPeptides()

    /** Synchronous snapshot used when validating a portable restore. */
    @Query("SELECT * FROM peptide ORDER BY name ASC")
    suspend fun getAllPeptidesSync(): List<PeptideEntity>
}
