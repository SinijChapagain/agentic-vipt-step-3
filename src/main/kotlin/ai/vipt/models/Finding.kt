package ai.vipt.models

/**
 * Normalized security finding for the VIPT pipeline.
 * Each finding flows from Identify (I) through Prioritize (P) and Treat (T).
 */
data class Finding(
    val findingId: String,
    val owaspCategory: String, // e.g., A01:2025-Broken Access Control
    val summary: String,
    val description: String = "",
    val evidence: String,
    val affectedAssets: List<String> = emptyList(),
    val confidence: Double = 0.0, // 0.0 to 1.0
    val severity: String? = null, // Low, Medium, High, Critical
    val riskScore: RiskScore? = null,
    val reproductionSteps: String? = null,
    val remediationGuidance: String? = null,
    val source: String? = null, // e.g., "DependencyTool"
    val status: FindingStatus = FindingStatus.IDENTIFIED
)

enum class FindingStatus {
    IDENTIFIED, VALIDATED, PRIORITIZED, TREATED, VERIFIED
}
