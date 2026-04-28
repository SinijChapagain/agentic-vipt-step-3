package ai.vipt.agents

import ai.vipt.models.Finding
import ai.vipt.owasp.OwasPackLoader
import ai.vipt.tools.DependencyScanner
import ai.vipt.tools.RawDependencyFinding
import java.nio.file.Path
import java.nio.file.Paths
import java.util.UUID

/**
 * Pure service for Stage I — Identify.
 * Runs dependency scan, normalizes to Finding, maps to OWASP A01–A10.
 * Deterministic; no LLM.
 */
object IdentifierService {

    private const val SCAN_TYPE_DEPENDENCY = "dependency"
    private const val FALLBACK_CATEGORY = "A03" // primary for dependency

    /**
     * Run identify: scan dependencies, normalize, assign owaspCategory.
     */
    fun identify(basePath: Path = Paths.get(System.getProperty("user.dir"))): List<Finding> {
        val rawFindings = DependencyScanner.scan(basePath)
        val pack = OwasPackLoader.load(basePath)
        return rawFindings.map { raw ->
            rawToFinding(raw, pack)
        }
    }

    private fun rawToFinding(
        raw: RawDependencyFinding,
        pack: ai.vipt.owasp.OwasPack?
    ): Finding {
        val findingType = buildFindingType(raw)
        val rawText = raw.description
        val owaspCategory = pack?.mapFindingToCategory(SCAN_TYPE_DEPENDENCY, findingType, rawText)
            ?: FALLBACK_CATEGORY
        val findingId = "dependency-${raw.packageId.replace(":", "-")}-${UUID.randomUUID().toString().take(8)}"
        val affectedAsset = "${raw.packageId}:${raw.version}"
        return Finding(
            findingId = findingId,
            owaspCategory = owaspCategory,
            summary = raw.description.take(200),
            evidence = raw.cve?.let { "CVE: $it" } ?: raw.description,
            affectedAssets = listOf(affectedAsset),
            confidence = "high",
            scanType = SCAN_TYPE_DEPENDENCY,
            severity = raw.severity,
            source = "DependencyTool"
        )
    }

    private fun buildFindingType(raw: RawDependencyFinding): String {
        val parts = mutableListOf<String>()
        raw.cve?.let { parts.add(it) }
        raw.description.let { parts.add(it) }
        return parts.joinToString(" ")
    }
}
