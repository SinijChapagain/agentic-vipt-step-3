package ai.vipt.orchestration

import ai.vipt.models.ViptContext
import ai.vipt.agents.*

/**
 * VIPT workflow orchestration: Validate → Identify → Prioritize → Treat → Verify → Report.
 * Uses deterministic calls for current Phase 1–6 execution.
 */
class ViptWorkflow(
    private val validatorAgent: ValidatorAgent = ValidatorAgent(),
    private val identifierAgent: IdentifierAgent = IdentifierAgent(),
    private val prioritizerAgent: PrioritizerAgent = PrioritizerAgent(),
    private val treatmentAgent: TreatmentAgent = TreatmentAgent(),
    private val verifierAgent: VerifierAgent = VerifierAgent(),
    private val reporterAgent: ReporterAgent = ReporterAgent()
) {

    /**
     * Executes the VIPT pipeline end-to-end.
     * V → I → P → T → Verify → Report
     */
    fun runWorkflow(initialContext: ViptContext): ViptContext {
        // V — Validate
        val validatedContext = validatorAgent.validate(initialContext)
        if (validatedContext.executionState.phaseStatuses["VALIDATE"] == ai.vipt.models.PhaseStatus.FAILED) {
            return validatedContext
        }

        // I — Identify
        val identifiedContext = identifierAgent.identify(validatedContext)

        // P — Prioritize
        val prioritizedContext = prioritizerAgent.prioritize(identifiedContext)

        // T — Treat
        val treatedContext = treatmentAgent.treat(prioritizedContext)

        // Verify
        val verifiedContext = verifierAgent.verify(treatedContext)

        // Report
        val finalReport = reporterAgent.report(verifiedContext)
        
        return verifiedContext.copy(
            metadata = verifiedContext.metadata + ("final_report" to finalReport)
        )
    }
}
