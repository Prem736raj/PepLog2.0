package com.peplog.app.core.model.repository

import com.peplog.app.core.model.Peptide
import kotlinx.coroutines.flow.Flow

/** User-entered compound names and legacy names needed to read older records. */
interface PeptideRepository {
    fun getAllPeptides(): Flow<List<Peptide>>
    suspend fun addCustomPeptide(peptide: Peptide)
}
