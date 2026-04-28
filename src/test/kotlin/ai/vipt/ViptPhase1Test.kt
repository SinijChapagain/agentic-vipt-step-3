package ai.vipt

import ai.vipt.models.*
import ai.vipt.orchestration.ViptWorkflow
import ai.vipt.agents.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ViptPhase1Test {

    @Test
    fun `ViptContext and Workflow initialization`() {
        // 1. Arrange: Create AppProfile and initial Context
        val appProfile = AppProfile(
            name = "TestApp",
            targetUrls = listOf("http://localhost:8080"),
            techStack = listOf("Kotlin", "Spring Boot")
        )
        val initialContext = ViptContext(appProfile = appProfile)

        // 2. Act: Run basic workflow
        val workflow = ViptWorkflow()
        val resultContext = workflow.runWorkflow(initialContext)

        // 3. Assert: Verify the context was updated through the phases
        assertNotNull(resultContext.executionState)
        assertEquals("REPORT", resultContext.executionState.currentPhase)
        
        // Check if report was generated in metadata
        assertTrue(resultContext.metadata.containsKey("final_report"))
        
        // Check if Phase 1 - 6 statuses are recorded
        val statuses = resultContext.executionState.phaseStatuses
        assertTrue(statuses.containsKey("VALIDATE"))
        assertTrue(statuses.containsKey("IDENTIFY"))
        assertTrue(statuses.containsKey("PRIORITIZE"))
        assertTrue(statuses.containsKey("TREAT"))
        assertTrue(statuses.containsKey("VERIFY"))
        
        // Since it's a mock/skeleton run, all should be COMPLETED
        assertEquals(PhaseStatus.COMPLETED, statuses["VALIDATE"])
    }
}
