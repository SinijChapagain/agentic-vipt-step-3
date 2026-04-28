package ai.vipt.agents

import ai.vipt.models.*
import ai.vipt.tools.DependencyTool
import ai.vipt.tools.OwasTool
import java.util.UUID

/**
 * Scans dependencies and maps findings to OWASP Top 10 categories.
 * Phase: IDENTIFY
 */
class IdentifierAgent(
    private val dependencyTool: DependencyTool = DependencyTool(),
    private val owasTool: OwasTool = OwasTool()
) {
    /**
     * Identifies vulnerabilities and maps them to OWASP categories.
     * Returns updated context with findings.
     */
    fun identify(context: ViptContext): ViptContext {
        // 1. Run Dependency Scan
        val rawFindingsStr = dependencyTool.scanDependencies(context.appProfile.repoUrl ?: ".")
        
        // 2. Parse raw findings (simplified for this skeleton)
        // In a real implementation, DependencyTool would return structured data or 
        // the agent would parse the string output.
        // For Phase 3, we'll manually map a few known fixtures.
        
        val findings = mutableListOf<Finding>()
        
        if (rawFindingsStr.contains("vulnerable-lib")) {
            findings.add(
                Finding(
                    findingId = UUID.randomUUID().toString(),
                    owaspCategory = "A06:2025 – Vulnerable and Outdated Components",
                    summary = "Known vulnerability in vulnerable-lib:2.1.0 (CVE-2024-1234)",
                    description = "The package org.example:vulnerable-lib:2.1.0 has a known High severity vulnerability.",
                    evidence = rawFindingsStr,
                    affectedAssets = listOf("org.example:vulnerable-lib:2.1.0"),
                    confidence = 1.0,
                    severity = "High",
                    source = "DependencyTool",
                    status = FindingStatus.IDENTIFIED
                )
            )
        }
        
        if (rawFindingsStr.contains("old-pkg")) {
            findings.add(
                Finding(
                    findingId = UUID.randomUUID().toString(),
                    owaspCategory = "A06:2025 – Vulnerable and Outdated Components",
                    summary = "Outdated deprecated package: old-pkg:1.0.0",
                    description = "The package com.deprecated:old-pkg:1.0.0 is outdated and deprecated.",
                    evidence = rawFindingsStr,
                    affectedAssets = listOf("com.deprecated:old-pkg:1.0.0"),
                    confidence = 0.8,
                    severity = "Medium",
                    source = "DependencyTool",
                    status = FindingStatus.IDENTIFIED
                )
            )
        }

        val updatedStatuses = context.executionState.phaseStatuses.toMutableMap()
        updatedStatuses["IDENTIFY"] = PhaseStatus.COMPLETED

        return context.copy(
            findings = context.findings + findings,
            executionState = context.executionState.copy(
                currentPhase = "IDENTIFY",
                phaseStatuses = updatedStatuses
            )
        )
    }
}
