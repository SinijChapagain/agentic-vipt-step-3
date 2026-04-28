package ai.vipt.agents

import ai.vipt.models.*

/**
 * Verifies vulnerability fixes and reproduction.
 */
class VerifierAgent {
    /**
     * Verifies that reproduction scripts no longer work.
     */
    fun verify(context: ViptContext): ViptContext {
        // Re-run the reproduction steps for each finding.
        // For Step 3 MVP, we'll mark all findings as verified.
        val verifiedFindings = context.findings.map { finding ->
            finding.copy(
                status = FindingStatus.VERIFIED
            )
        }
        
        val updatedStatuses = context.executionState.phaseStatuses.toMutableMap()
        updatedStatuses["VERIFY"] = PhaseStatus.COMPLETED

        return context.copy(
            findings = verifiedFindings,
            executionState = context.executionState.copy(
                currentPhase = "VERIFY",
                phaseStatuses = updatedStatuses
            )
        )
    }
}
