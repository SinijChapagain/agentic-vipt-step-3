package ai.vipt.tools

import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.reflect.ToolSet
import ai.vipt.agents.IdentifierService
import java.nio.file.Paths

/**
 * Koog tool for running the Identify stage (Stage I).
 * Runs dependency scan, normalizes findings, maps to OWASP A01–A10.
 */
@LLMDescription("Tools for running security identification: scan dependencies and map findings to OWASP Top 10:2025")
class IdentifierTool : ToolSet {

    /**
     * Run identify: scan dependencies and return findings with OWASP categories.
     */
    @Tool
    @LLMDescription("Run identify stage: scan dependencies and map findings to OWASP categories (A01–A10)")
    fun runIdentify(
        @LLMDescription("Project root path; default . for current dir")
        basePath: String? = null
    ): String {
        val path = (basePath?.trim()?.takeIf { it.isNotBlank() } ?: ".")
            .let { Paths.get(it).toAbsolutePath().normalize() }
        val findings = IdentifierService.identify(path)
        if (findings.isEmpty()) {
            return "No findings (or not a Gradle project at $path)."
        }
        return findings.joinToString("\n\n") { f ->
            "• [${f.owaspCategory}] ${f.summary}\n  Evidence: ${f.evidence} | Affected: ${f.affectedAssets.joinToString(", ")}"
        }
    }
}
