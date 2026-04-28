package ai.vipt.models

/**
 * Validated app profile: scope, targets, tech stack, etc.
 */
data class AppProfile(
    val name: String,
    val techStack: List<String> = emptyList(),
    val repoUrl: String? = null,
    val targetUrls: List<String> = emptyList(),
    val scope: String? = null,
    val exclusions: List<String> = emptyList()
)
