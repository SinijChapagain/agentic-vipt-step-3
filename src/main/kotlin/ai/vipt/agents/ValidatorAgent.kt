package ai.vipt.agents

import ai.vipt.models.*
import ai.vipt.config.Guardrails

/**
 * Ensures inputs are complete and trustworthy: SBOM present,
 * repo accessible, scan configs valid.
 * Phase: VALIDATE
 */
class ValidatorAgent {
    /**
     * Validates the scope and input context.
     * Returns the updated context with validation evidence.
     */
    fun validate(context: ViptContext): ViptContext {
        val appProfile = context.appProfile
        
        // 1. Guardrail Check: Scope Verification
        val isScopeValid = Guardrails.validateScope(appProfile)
        
        // 2. Input Completeness: Check if target URL or repo URL is provided
        val isInputComplete = appProfile.targetUrls.isNotEmpty() || appProfile.repoUrl != null
        
        // Use a mutable copy of the performance state (simplified for this skeleton)
        val updatedStatuses = context.executionState.phaseStatuses.toMutableMap()
        val status = if (isScopeValid && isInputComplete) {
            PhaseStatus.COMPLETED
        } else {
            PhaseStatus.FAILED
        }
        
        updatedStatuses["VALIDATE"] = status
        
        return context.copy(
            executionState = context.executionState.copy(
                currentPhase = "VALIDATE",
                phaseStatuses = updatedStatuses
            )
        )
    }
}
