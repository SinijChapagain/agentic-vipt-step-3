package ai.vipt.models

/**
 * Risk score and prioritization data based on human-expert thinking.
 */
data class RiskScore(
    val severityScore: Double,    // 0.0 - 10.0
    val exploitability: Double,   // 0.0 - 1.0
    val blastRadius: Double,      // 0.0 - 1.0
    val prevalence: Double,       // 0.0 - 1.0
    val confidence: Double        // 0.0 - 1.0
) {
    /**
     * Calculates an overall risk score using a weighted formula.
     */
    val overallScore: Double 
        get() = (severityScore * 0.4 + exploitability * 0.3 + blastRadius * 0.3) * confidence
}
