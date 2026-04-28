package ai.vipt.agents

import ai.vipt.models.*

/**
 * Generates fix guidance and reproduction steps.
 * Phase: TREAT
 */
class TreatmentAgent {
    /**
     * Generates remediation guidance for prioritized findings.
     */
    fun treat(context: ViptContext): ViptContext {
        val treatedFindings = context.findings.map { finding ->
            val guidance = if (finding.summary.contains("vulnerable-lib")) {
                "Remediation Guidance: Upgrade org.example:vulnerable-lib to version 2.1.1. \n" +
                "Steps to reproduce: Run 'gradle dependencies | grep vulnerable-lib' to confirm version 2.1.0."
            } else if (finding.summary.contains("old-pkg")) {
                "Remediation Guidance: Remove deprecated package com.deprecated:old-pkg. \n" +
                "Steps to reproduce: Run 'gradle dependencies | grep old-pkg' to confirm presence."
            } else {
                "Remediation Guidance: General upgrade recommended for ${finding.summary}"
            }
            
            finding.copy(
                remediationGuidance = guidance,
                status = FindingStatus.TREATED
            )
        }
        
        val updatedStatuses = context.executionState.phaseStatuses.toMutableMap()
        updatedStatuses["TREAT"] = PhaseStatus.COMPLETED

        return context.copy(
            findings = treatedFindings,
            executionState = context.executionState.copy(
                currentPhase = "TREAT",
                phaseStatuses = updatedStatuses
            )
        )
    }
}
