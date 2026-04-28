package ai.vipt.agents

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.nio.file.Paths

class IdentifierServiceTest {

    @Test
    fun `identify returns non-empty findings for Gradle project`() {
        val baseDir = Paths.get(System.getProperty("user.dir"))
        val findings = IdentifierService.identify(baseDir)
        assertTrue(findings.isNotEmpty())
    }

    @Test
    fun `each finding has valid owaspCategory A01-A10`() {
        val baseDir = Paths.get(System.getProperty("user.dir"))
        val findings = IdentifierService.identify(baseDir)
        val validCategories = Regex("A0[1-9]|A10")
        findings.forEach { f ->
            assertTrue(f.owaspCategory.matches(validCategories)) { "Invalid category: ${f.owaspCategory}" }
        }
    }

    @Test
    fun `CVE findings map to A03`() {
        val baseDir = Paths.get(System.getProperty("user.dir"))
        val findings = IdentifierService.identify(baseDir)
        val cveFinding = findings.find { it.evidence.contains("CVE") }
        assertTrue(cveFinding != null) { "Expected at least one CVE finding from fixture" }
        assertEquals("A03", cveFinding!!.owaspCategory)
    }

    @Test
    fun `findingId is unique per finding`() {
        val baseDir = Paths.get(System.getProperty("user.dir"))
        val findings = IdentifierService.identify(baseDir)
        val ids = findings.map { it.findingId }.toSet()
        assertEquals(findings.size, ids.size)
    }

    @Test
    fun `summary and evidence are non-blank`() {
        val baseDir = Paths.get(System.getProperty("user.dir"))
        val findings = IdentifierService.identify(baseDir)
        findings.forEach { f ->
            assertTrue(f.summary.isNotBlank())
            assertTrue(f.evidence.isNotBlank())
        }
    }

    @Test
    fun `identify returns empty for non-Gradle directory`() {
        val findings = IdentifierService.identify(Paths.get("/tmp"))
        assertTrue(findings.isEmpty())
    }
}
