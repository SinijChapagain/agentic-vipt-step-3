package ai.vipt.config

import ai.vipt.models.AppProfile

/**
 * Enforces production-grade security guardrails for the agentic system.
 */
object Guardrails {

    /**
     * Prevents the system from attacking production environments unless explicitly allowed.
     */
    fun validateScope(appProfile: AppProfile): Boolean {
        // Enforce: only scan approved targets
        if (appProfile.targetUrls.isEmpty()) return false
        
        // Example check: deny scanning of known non-test domains
        val productionKeywords = listOf("production", "api.real", "payment")
        return appProfile.targetUrls.none { url ->
            productionKeywords.any { url.contains(it) }
        }
    }

    /**
     * Ensure no code modifications are made without manual approval (no auto-merge).
     */
    fun canAutoApplyFix(): Boolean = false

    /**
     * Ensure sensitive data (secrets, keys) are not leaked in logs or reports.
     */
    fun sanitizeOutput(rawOutput: String): String {
        // Basic implementation to redact potential secrets (regex)
        return rawOutput.replace(Regex("[A-Za-z0-9+/]{40}"), "****REDACTED****")
    }
}
