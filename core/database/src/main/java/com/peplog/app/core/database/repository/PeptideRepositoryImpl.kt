package com.peplog.app.core.database.repository

import com.peplog.app.core.database.dao.PeptideDao
import com.peplog.app.core.database.entity.toDomain
import com.peplog.app.core.database.entity.toEntity
import com.peplog.app.core.model.Peptide
import com.peplog.app.core.model.repository.PeptideRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PeptideRepositoryImpl @Inject constructor(
    private val peptideDao: PeptideDao
) : PeptideRepository {
    override fun getAllPeptides(): Flow<List<Peptide>> =
        peptideDao.getAllPeptides().map { rows -> rows.map { it.toDomain() } }

    override suspend fun addCustomPeptide(peptide: Peptide) {
        require(peptide.id.startsWith(CUSTOM_ID_PREFIX)) { "Custom peptide IDs must use the custom namespace" }
        require(peptide.name.isNotBlank() && peptide.name.length <= 80) {
            "Custom peptide name must be between 1 and 80 characters"
        }
        require(peptide.category.isNotBlank() && peptide.category.length <= 40) {
            "Custom peptide category must be between 1 and 40 characters"
        }
        val halfLifeHours = peptide.halfLifeHours
        require(halfLifeHours == null ||
            (halfLifeHours.isFinite() && halfLifeHours > 0.0)
        ) { "Custom peptide half-life is invalid" }
        peptideDao.insertAll(listOf(peptide.toEntity()))
    }

    private companion object {
        const val CUSTOM_ID_PREFIX = "custom-"
    }
}
