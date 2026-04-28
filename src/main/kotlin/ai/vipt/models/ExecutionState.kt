package ai.vipt.models

import java.time.Instant

/**
 * Tracks the execution state of the VIPT workflow.
 */
data class ExecutionState(
    val currentPhase: String = "INITIALIZING",
    val phaseStatuses: Map<String, PhaseStatus> = emptyMap(),
    val startTime: Instant = Instant.now(),
    val lastUpdateTime: Instant = Instant.now(),
    val endTime: Instant? = null
)

enum class PhaseStatus {
    PENDING, IN_PROGRESS, COMPLETED, FAILED, SKIPPED
}
