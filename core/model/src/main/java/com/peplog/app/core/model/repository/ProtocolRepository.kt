package com.peplog.app.core.model.repository

import com.peplog.app.core.model.Protocol
import com.peplog.app.core.model.Peptide
import com.peplog.app.core.model.ProtocolCompound
import com.peplog.app.core.model.DoseLog
import com.peplog.app.core.model.ProtocolWithCompounds
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface defining operations on cycle stacks and compounds.
 */
interface ProtocolRepository {
    suspend fun renewDoseSchedules(now: Long)
    fun getAllProtocols(): Flow<List<Protocol>>
    fun getAllCompounds(): Flow<List<ProtocolCompound>>
    fun getActiveProtocols(): Flow<List<ProtocolWithCompounds>>
    fun getProtocolById(id: String): Flow<ProtocolWithCompounds?>
    suspend fun insertProtocol(protocol: Protocol)
    suspend fun insertProtocolWithCompoundAndDoseSchedule(
        protocol: Protocol,
        compound: ProtocolCompound,
        doseLogs: List<DoseLog>,
        newPeptide: Peptide? = null,
    )
    suspend fun insertStandaloneDose(
        peptide: Peptide,
        protocol: Protocol,
        compound: ProtocolCompound,
        dose: DoseLog,
    )
    suspend fun updateProtocol(protocol: Protocol)
    suspend fun deleteProtocol(id: String)
    suspend fun insertCompound(compound: ProtocolCompound)
    suspend fun insertCompoundWithDoseSchedule(compound: ProtocolCompound, doseLogs: List<DoseLog>)
    suspend fun updateCompound(compound: ProtocolCompound)
    suspend fun deleteCompound(id: String)
}
