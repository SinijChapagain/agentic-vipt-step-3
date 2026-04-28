package ai.vipt.config

/**
 * Application security configuration structure.
 */
data class AppConfig(
    val scanDepth: Int = 1,
    val timeoutSeconds: Int = 300,
    val allowExperimentalTools: Boolean = false,
    val notifyOnCriticalFinding: Boolean = true
)
