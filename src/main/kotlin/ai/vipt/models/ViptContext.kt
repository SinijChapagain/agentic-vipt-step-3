package ai.vipt.models

/**
 * Global context object for the VIPT workflow.
 * This is the "single source of truth" passed between agents.
 */
data class ViptContext(
    val appProfile: AppProfile,
    val findings: List<Finding> = emptyList(),
    val executionState: ExecutionState = ExecutionState(),
    val metadata: Map<String, String> = emptyMap()
)
