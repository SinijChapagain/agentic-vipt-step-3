package ai.vipt.agents

import ai.vipt.models.*
import java.util.UUID

/**
 * Calculates risk scores and prioritizes vulnerabilities.
 * Phase: PRIORITIZE
 */
class PrioritizerAgent {
    /**
     * Prioritizes findings based on severity, exploitability, and blast radius.
     */
    fun prioritize(context: ViptContext): ViptContext {
        val prioritizedFindings = context.findings.map { finding ->
            // Expert logic: map string severity to numeric score
            val severityValue = when (finding.severity?.lowercase()) {
                "critical" -> 10.0
                "high" -> 8.0
                "medium" -> 5.0
                "low" -> 2.0
                else -> 1.0
            }
            
            // Heuristic scoring for Step 3 MVP
            val riskScore = RiskScore(
                severityScore = severityValue,
                exploitability = 0.8, // Default high for dependencies
                blastRadius = 0.5,    // Default medium
                prevalence = 0.7,      // Default high
                confidence = finding.confidence
            )
            
            finding.copy(
                riskScore = riskScore,
                status = FindingStatus.PRIORITIZED
            )
        }.sortedByDescending { it.riskScore?.overallScore ?: 0.0 }
        
        val updatedStatuses = context.executionState.phaseStatuses.toMutableMap()
        updatedStatuses["PRIORITIZE"] = PhaseStatus.COMPLETED

        return context.copy(
            findings = prioritizedFindings,
            executionState = context.executionState.copy(
                currentPhase = "PRIORITIZE",
                phaseStatuses = updatedStatuses
            )
        )
    }
}
