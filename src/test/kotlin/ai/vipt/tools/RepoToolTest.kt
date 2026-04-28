package ai.vipt.tools

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class RepoToolTest {

    private val repoTool = RepoTool()

    @Test
    fun `readRepoConfig returns file contents when file exists`() {
        val result = repoTool.readRepoConfig("config/sample.yaml")
        assertFalse(result.startsWith("Error:"), "Expected file contents, got: $result")
        assertTrue(result.contains("agentic-vipt") || result.contains("app:"), "Expected YAML content, got: $result")
    }

    @Test
    fun `readRepoConfig returns error when file does not exist`() {
        val result = repoTool.readRepoConfig("nonexistent.yaml")
        assertTrue(result.contains("Error") && result.contains("not found"), "Expected 'not found' error, got: $result")
    }

    @Test
    fun `readRepoConfig returns error for path traversal attempt`() {
        val result = repoTool.readRepoConfig("../../../etc/passwd")
        assertTrue(result.startsWith("Error:") && result.contains("Path traversal"), "Expected path traversal error, got: $result")
    }
}
