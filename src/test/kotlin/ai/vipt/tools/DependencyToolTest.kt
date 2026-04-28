package ai.vipt.tools

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.nio.file.Paths

class DependencyToolTest {

    @Test
    fun `scanDependencies returns non-empty string for Gradle project`() {
        val baseDir = Paths.get(System.getProperty("user.dir"))
        val tool = DependencyTool()
        val result = tool.scanDependencies(baseDir.toString())
        assertTrue(result.isNotBlank())
        assertTrue(result.contains("org.example") || result.contains("vulnerable"))
        assertTrue(result.contains("CVE") || result.contains("deprecated"))
    }

    @Test
    fun `scanDependencies returns error for invalid path`() {
        val tool = DependencyTool()
        val result = tool.scanDependencies("/nonexistent/path/12345")
        assertTrue(result.contains("Error") || result.contains("not found"))
    }

    @Test
    fun `DependencyScanner returns fixture findings for Gradle project`() {
        val baseDir = Paths.get(System.getProperty("user.dir"))
        val findings = DependencyScanner.scan(baseDir)
        assertEquals(2, findings.size)
        assertTrue(findings.any { it.cve != null && it.cve.contains("CVE") })
        assertTrue(findings.any { it.description.contains("deprecated") || it.description.contains("outdated") })
    }

    @Test
    fun `DependencyScanner returns empty for non-Gradle directory`() {
        val findings = DependencyScanner.scan(Paths.get("/tmp"))
        assertTrue(findings.isEmpty())
    }
}
