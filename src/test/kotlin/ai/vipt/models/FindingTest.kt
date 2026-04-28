package ai.vipt.models

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class FindingTest {

    @Test
    fun `Finding creation with required fields`() {
        val f = Finding(
            findingId = "test-1",
            owaspCategory = "A03",
            summary = "Vulnerable dependency",
            evidence = "CVE-2024-1234",
            affectedAssets = listOf("org.example:lib:1.0")
        )
        assertEquals("test-1", f.findingId)
        assertEquals("A03", f.owaspCategory)
        assertEquals("Vulnerable dependency", f.summary)
        assertEquals("CVE-2024-1234", f.evidence)
        assertEquals(listOf("org.example:lib:1.0"), f.affectedAssets)
    }

    @Test
    fun `Finding with optional fields`() {
        val f = Finding(
            findingId = "test-2",
            owaspCategory = "A08",
            summary = "Unsigned artifact",
            evidence = "Package not signed",
            affectedAssets = emptyList(),
            confidence = "high",
            scanType = "dependency",
            severity = "Medium",
            source = "DependencyTool"
        )
        assertEquals("high", f.confidence)
        assertEquals("dependency", f.scanType)
        assertEquals("Medium", f.severity)
        assertEquals("DependencyTool", f.source)
    }

    @Test
    fun `Finding toString contains category and summary`() {
        val f = Finding(
            findingId = "test-3",
            owaspCategory = "A03",
            summary = "CVE in lib",
            evidence = "CVE-2024-1234",
            affectedAssets = listOf("a:b:1.0")
        )
        val s = f.toString()
        assertTrue(s.contains("A03"))
        assertTrue(s.contains("CVE in lib"))
        assertTrue(s.contains("a:b:1.0"))
    }
}
