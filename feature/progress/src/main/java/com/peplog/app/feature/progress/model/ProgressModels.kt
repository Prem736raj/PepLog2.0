package com.peplog.app.feature.progress.model

import com.peplog.app.core.model.BiomarkerLog
import com.peplog.app.core.model.ProgressPhoto
import com.peplog.app.core.model.Protocol
import com.peplog.app.core.model.SideEffectLog

enum class ProgressTab(val displayName: String) {
    PHOTOS("Photos"),
    BIOMARKERS("Biomarkers"),
    SUBJECTIVE("Wellness & Mood"),
    BODY_METRICS("Body Metrics")
}

enum class PhotoCategory(val displayName: String) {
    ALL("All Photos"),
    FRONT("Front View"),
    SIDE("Side View"),
    BACK("Back View"),
    DETAIL("Detail / Close-up"),
    OTHER("Other")
}

enum class BiomarkerCategory(val displayName: String) {
    HORMONES("Hormones & Growth"),
    METABOLIC("Metabolic & Glycemic"),
    LIPIDS("Cardiovascular & Lipids"),
    BLOOD_CBC("Complete Blood Count (CBC)"),
    KIDNEY_ELECTROLYTES("Kidney & Electrolytes"),
    LIVER_ORGAN("Liver & Metabolic Organ"),
    OTHER("Other Biomarkers")
}

/**
 * Name and unit shortcuts for entering personal lab records; no interpretation.
 */
data class BiomarkerDefinition(
    val name: String,
    val category: BiomarkerCategory,
    val defaultUnit: String
)

/**
 * Optional lab-name shortcuts. Users must copy values and units from their own lab report.
 */
object BiomarkerCatalog {
    val definitions = listOf(
        // 1. Hormones & Growth Factors
        BiomarkerDefinition("IGF-1 (Somatomedin C)", BiomarkerCategory.HORMONES, "ng/mL"),
        BiomarkerDefinition("Total Testosterone", BiomarkerCategory.HORMONES, "ng/dL"),
        BiomarkerDefinition("Free Testosterone", BiomarkerCategory.HORMONES, "pg/mL"),
        BiomarkerDefinition("Estradiol (E2 - Sensitive)", BiomarkerCategory.HORMONES, "pg/mL"),
        BiomarkerDefinition("DHEA-Sulfate", BiomarkerCategory.HORMONES, "µg/dL"),
        BiomarkerDefinition("Growth Hormone (GH)", BiomarkerCategory.HORMONES, "ng/mL"),
        BiomarkerDefinition("Prolactin", BiomarkerCategory.HORMONES, "ng/mL"),
        BiomarkerDefinition("Cortisol (AM Fasting)", BiomarkerCategory.HORMONES, "µg/dL"),
        BiomarkerDefinition("SHBG", BiomarkerCategory.HORMONES, "nmol/L"),
        BiomarkerDefinition("Luteinizing Hormone (LH)", BiomarkerCategory.HORMONES, "mIU/mL"),
        BiomarkerDefinition("FSH", BiomarkerCategory.HORMONES, "mIU/mL"),
        BiomarkerDefinition("IGFBP-3", BiomarkerCategory.HORMONES, "mg/L"),
        BiomarkerDefinition("TSH (Thyroid Stimulating)", BiomarkerCategory.HORMONES, "µIU/mL"),
        BiomarkerDefinition("Free T3", BiomarkerCategory.HORMONES, "pg/mL"),
        BiomarkerDefinition("Free T4", BiomarkerCategory.HORMONES, "ng/dL"),
        BiomarkerDefinition("Reverse T3", BiomarkerCategory.HORMONES, "ng/dL"),

        // 2. Metabolic & Glycemic
        BiomarkerDefinition("Fasting Blood Glucose", BiomarkerCategory.METABOLIC, "mg/dL"),
        BiomarkerDefinition("HbA1c (Glycated Hemoglobin)", BiomarkerCategory.METABOLIC, "%"),
        BiomarkerDefinition("Fasting Insulin", BiomarkerCategory.METABOLIC, "µIU/mL"),
        BiomarkerDefinition("HOMA-IR Score", BiomarkerCategory.METABOLIC, "index"),
        BiomarkerDefinition("C-Peptide", BiomarkerCategory.METABOLIC, "ng/mL"),
        BiomarkerDefinition("Leptin", BiomarkerCategory.METABOLIC, "ng/mL"),
        BiomarkerDefinition("Adiponectin", BiomarkerCategory.METABOLIC, "µg/mL"),

        // 3. Cardiovascular & Lipids
        BiomarkerDefinition("Total Cholesterol", BiomarkerCategory.LIPIDS, "mg/dL"),
        BiomarkerDefinition("HDL Cholesterol", BiomarkerCategory.LIPIDS, "mg/dL"),
        BiomarkerDefinition("LDL Cholesterol (Direct)", BiomarkerCategory.LIPIDS, "mg/dL"),
        BiomarkerDefinition("Triglycerides", BiomarkerCategory.LIPIDS, "mg/dL"),
        BiomarkerDefinition("Apolipoprotein B (ApoB)", BiomarkerCategory.LIPIDS, "mg/dL"),
        BiomarkerDefinition("Apolipoprotein A1 (ApoA1)", BiomarkerCategory.LIPIDS, "mg/dL"),
        BiomarkerDefinition("Lipoprotein(a) / Lp(a)", BiomarkerCategory.LIPIDS, "nmol/L"),
        BiomarkerDefinition("High-Sensitivity CRP (hs-CRP)", BiomarkerCategory.LIPIDS, "mg/L"),
        BiomarkerDefinition("Homocysteine", BiomarkerCategory.LIPIDS, "µmol/L"),

        // 4. CBC & Blood Metrics
        BiomarkerDefinition("Hemoglobin", BiomarkerCategory.BLOOD_CBC, "g/dL"),
        BiomarkerDefinition("Hematocrit", BiomarkerCategory.BLOOD_CBC, "%"),
        BiomarkerDefinition("Red Blood Cell Count (RBC)", BiomarkerCategory.BLOOD_CBC, "M/µL"),
        BiomarkerDefinition("White Blood Cell Count (WBC)", BiomarkerCategory.BLOOD_CBC, "K/µL"),
        BiomarkerDefinition("Platelet Count", BiomarkerCategory.BLOOD_CBC, "K/µL"),
        BiomarkerDefinition("Ferritin", BiomarkerCategory.BLOOD_CBC, "ng/mL"),
        BiomarkerDefinition("Serum Iron", BiomarkerCategory.BLOOD_CBC, "µg/dL"),

        // 5. Kidney & Electrolytes
        BiomarkerDefinition("eGFR (Glomerular Filtration)", BiomarkerCategory.KIDNEY_ELECTROLYTES, "mL/min/1.73m²"),
        BiomarkerDefinition("Serum Creatinine", BiomarkerCategory.KIDNEY_ELECTROLYTES, "mg/dL"),
        BiomarkerDefinition("Blood Urea Nitrogen (BUN)", BiomarkerCategory.KIDNEY_ELECTROLYTES, "mg/dL"),
        BiomarkerDefinition("Cystatin C", BiomarkerCategory.KIDNEY_ELECTROLYTES, "mg/L"),
        BiomarkerDefinition("Sodium", BiomarkerCategory.KIDNEY_ELECTROLYTES, "mEq/L"),
        BiomarkerDefinition("Potassium", BiomarkerCategory.KIDNEY_ELECTROLYTES, "mEq/L"),
        BiomarkerDefinition("Magnesium (Serum)", BiomarkerCategory.KIDNEY_ELECTROLYTES, "mg/dL"),

        // 6. Liver & Organ Health
        BiomarkerDefinition("ALT (Alanine Aminotransferase)", BiomarkerCategory.LIVER_ORGAN, "U/L"),
        BiomarkerDefinition("AST (Aspartate Aminotransferase)", BiomarkerCategory.LIVER_ORGAN, "U/L"),
        BiomarkerDefinition("GGT (Gamma-Glutamyl Transferase)", BiomarkerCategory.LIVER_ORGAN, "U/L"),
        BiomarkerDefinition("Total Bilirubin", BiomarkerCategory.LIVER_ORGAN, "mg/dL"),
        BiomarkerDefinition("Alkaline Phosphatase (ALP)", BiomarkerCategory.LIVER_ORGAN, "U/L"),
        BiomarkerDefinition("Albumin", BiomarkerCategory.LIVER_ORGAN, "g/dL")
    )

    fun findDefinition(name: String): BiomarkerDefinition? {
        return definitions.firstOrNull { it.name.equals(name, ignoreCase = true) || it.name.startsWith(name, ignoreCase = true) }
    }
}

/**
 * UI model for displaying a recorded lab result without clinical classification.
 */
data class BiomarkerUiModel(
    val log: BiomarkerLog,
    val category: BiomarkerCategory,
    val formattedDate: String
)

/**
 * UI representation of a day's subjective check-in.
 */
data class DailySubjectiveCheckIn(
    val date: Long,
    val formattedDate: String,
    val mood: Int?,
    val energy: Int?,
    val sleep: Int?,
    val pain: Int?,
    val libido: Int?,
    val sideEffects: List<SideEffectLog>,
    val notes: String?
)

/**
 * Body metrics record (weight, fat %, muscle, waist).
 */
data class BodyMetricUiModel(
    val date: Long,
    val formattedDate: String,
    val weightKg: Double?,
    val bodyFatPercent: Double?,
    val muscleMassKg: Double?,
    val waistCm: Double?,
    val deltaWeightKg: Double?,
    val notes: String?
)

/**
 * Comprehensive UI State for the Progress Screen.
 */
sealed interface ProgressUiState {
    data object Loading : ProgressUiState
    data class Success(
        val activeTab: ProgressTab = ProgressTab.PHOTOS,
        val photos: List<ProgressPhoto> = emptyList(),
        val selectedCategory: PhotoCategory = PhotoCategory.ALL,
        val biomarkerLogs: List<BiomarkerUiModel> = emptyList(),
        val subjectiveCheckIns: List<DailySubjectiveCheckIn> = emptyList(),
        val latestCheckIn: DailySubjectiveCheckIn? = null,
        val bodyMetrics: List<BodyMetricUiModel> = emptyList(),
        val latestWeight: Double? = null,
        val weightDeltaTotal: Double? = null,
        val activeProtocols: List<Protocol> = emptyList()
    ) : ProgressUiState
}
