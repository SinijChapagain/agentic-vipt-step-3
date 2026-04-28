package ai.vipt.tools

import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.reflect.ToolSet
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

/**
 * Raw finding from dependency scan (before OWASP mapping).
 * Used internally between DependencyScanner and IdentifierService.
 */
data class RawDependencyFinding(
    val packageId: String,
    val version: String,
    val cve: String? = null,
    val severity: String? = null,
    val description: String
)

/**
 * Fixture-based dependency scanner for Step 3 MVP.
 * Returns deterministic fixture findings for validating the Identifier flow.
 */
object DependencyScanner {

    /**
     * Scan dependencies at basePath. For MVP, returns fixture findings.
     * No external scan; validates normalization and OWASP mapping.
     */
    fun scan(basePath: Path): List<RawDependencyFinding> {
        // Check for Gradle project (build.gradle or build.gradle.kts)
        val buildFile = basePath.resolve("build.gradle.kts")
        val buildFileAlt = basePath.resolve("build.gradle")
        if (!Files.exists(buildFile) && !Files.exists(buildFileAlt)) {
            return emptyList()
        }
        return fixtureFindings()
    }

    private fun fixtureFindings(): List<RawDependencyFinding> = listOf(
        RawDependencyFinding(
            packageId = "org.example:vulnerable-lib",
            version = "2.1.0",
            cve = "CVE-2024-1234",
            severity = "High",
            description = "CVE-2024-1234: Known vulnerability in dependency"
        ),
        RawDependencyFinding(
            packageId = "com.deprecated:old-pkg",
            version = "1.0.0",
            cve = null,
            severity = "Medium",
            description = "Outdated deprecated package; upgrade recommended"
        )
    )
}

/**
 * Dependency scanning tool adapter.
 * Fixture-based for Step 3 MVP; migrate to real scan (OSS Index, Dependency-Check) later.
 */
@LLMDescription("Tools for scanning project dependencies for vulnerabilities")
class DependencyTool : ToolSet {

    /**
     * Scan dependencies at the given path. Returns raw findings (CVE, severity, etc.).
     * Default: current working directory.
     */
    @Tool
    @LLMDescription("Scan project dependencies for vulnerabilities. Use default path (.) for current project.")
    fun scanDependencies(
        @LLMDescription("Project root path; default . for current dir")
        basePath: String? = null
    ): String {
        val path = (basePath?.trim()?.takeIf { it.isNotBlank() } ?: ".")
            .let { Paths.get(it).toAbsolutePath().normalize() }
        if (!Files.exists(path) || !Files.isDirectory(path)) {
            return "Error: Directory not found: $path"
        }
        val findings = DependencyScanner.scan(path)
        if (findings.isEmpty()) {
            return "No dependency findings (or not a Gradle project)."
        }
        return formatFindings(findings)
    }

    private fun formatFindings(findings: List<RawDependencyFinding>): String =
        findings.joinToString("\n") { f ->
            val cvePart = f.cve?.let { " | CVE: $it" } ?: ""
            "[${f.severity ?: "?"}] ${f.packageId}:${f.version}$cvePart — ${f.description}"
        }
}
