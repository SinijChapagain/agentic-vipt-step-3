package ai.vipt.tools

import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.reflect.ToolSet
import ai.vipt.owasp.OwasPackLoader

/**
 * Tools for querying the OWASP Top 10:2025 knowledge pack.
 * Used by agents to list categories and map findings.
 */
@LLMDescription("Tools for querying OWASP Top 10:2025 security categories and mapping findings")
class OwasTool : ToolSet {

    /**
     * List all OWASP Top 10:2025 categories (A01–A10).
     */
    @Tool
    @LLMDescription("List all OWASP Top 10:2025 categories with id and name")
    fun listCategories(): String {
        val pack = OwasPackLoader.load() ?: return "Error: Could not load OWASP pack from data/owasp/"
        return pack.categories.joinToString("\n") { "${it.id}: ${it.name}" }
    }

    /**
     * Get details for a specific OWASP category (e.g. A01, A05).
     */
    @Tool
    @LLMDescription("Get details for an OWASP category by id, e.g. A01 or A05")
    fun getCategory(
        @LLMDescription("OWASP category id, e.g. A01, A05")
        categoryId: String
    ): String {
        val pack = OwasPackLoader.load() ?: return "Error: Could not load OWASP pack"
        val cat = pack.getCategoryById(categoryId.trim())
            ?: return "Error: Category not found: $categoryId. Use listCategories to see available ids."
        return "**${cat.id}: ${cat.name}**\n${cat.description}\nTypical signals: ${cat.typicalSignals.joinToString(", ")}"
    }

    /**
     * Map a finding type to an OWASP category based on scan type and finding description.
     */
    @Tool
    @LLMDescription("Map a security finding to an OWASP category given scan type (SAST, DAST, dependency) and finding description")
    fun mapFindingToCategory(
        @LLMDescription("Scan type: SAST, DAST, dependency, SBOM, or config")
        scanType: String,
        @LLMDescription("Finding type or description, e.g. SQL injection, IDOR, CVE")
        findingDescription: String
    ): String {
        val pack = OwasPackLoader.load() ?: return "Error: Could not load OWASP pack"
        val categoryId = pack.mapFindingToCategory(scanType, findingDescription)
            ?: return "Could not map to OWASP category. Try listCategories for available categories."
        val cat = pack.getCategoryById(categoryId)
        return if (cat != null) "Maps to ${cat.id}: ${cat.name}" else "Maps to $categoryId"
    }
}
