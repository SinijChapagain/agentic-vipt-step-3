package ai.vipt.owasp

/**
 * OWASP Top 10:2025 category definition.
 * Loaded from data/owasp/categories.yaml.
 */
data class OwasCategory(
    val id: String,
    val name: String,
    val description: String,
    val typicalSignals: List<String> = emptyList()
)
