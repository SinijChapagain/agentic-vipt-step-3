package ai.vipt.owasp

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.nio.file.Paths

class OwasPackLoaderTest {

    @Test
    fun `load returns pack with all A01-A10 categories when run from project root`() {
        val baseDir = Paths.get(System.getProperty("user.dir"))
        val pack = OwasPackLoader.load(baseDir)
        assertNotNull(pack)
        assertEquals(10, pack!!.categories.size)
        val ids = pack.categories.map { it.id }.sorted()
        assertEquals(
            listOf("A01", "A02", "A03", "A04", "A05", "A06", "A07", "A08", "A09", "A10"),
            ids
        )
    }

    @Test
    fun `getCategoryById returns correct category`() {
        val baseDir = Paths.get(System.getProperty("user.dir"))
        val pack = OwasPackLoader.load(baseDir)!!
        val a05 = pack.getCategoryById("A05")
        assertNotNull(a05)
        assertEquals("Injection", a05!!.name)
        assertTrue(a05.typicalSignals.any { it.contains("sql") })
    }

    @Test
    fun `mapFindingToCategory maps SAST sql injection to A05`() {
        val baseDir = Paths.get(System.getProperty("user.dir"))
        val pack = OwasPackLoader.load(baseDir)!!
        val result = pack.mapFindingToCategory("SAST", "SQL injection vulnerability")
        assertEquals("A05", result)
    }

    @Test
    fun `mapFindingToCategory maps DAST IDOR to A01`() {
        val baseDir = Paths.get(System.getProperty("user.dir"))
        val pack = OwasPackLoader.load(baseDir)!!
        val result = pack.mapFindingToCategory("DAST", "Insecure direct object reference (IDOR)")
        assertEquals("A01", result)
    }

    @Test
    fun `mapFindingToCategory maps dependency CVE to A03`() {
        val baseDir = Paths.get(System.getProperty("user.dir"))
        val pack = OwasPackLoader.load(baseDir)!!
        val result = pack.mapFindingToCategory("dependency", "CVE-2024-1234 critical vulnerability")
        assertEquals("A03", result)
    }

    @Test
    fun `mapFindingToCategory falls back to primary category when no pattern matches`() {
        val baseDir = Paths.get(System.getProperty("user.dir"))
        val pack = OwasPackLoader.load(baseDir)!!
        val result = pack.mapFindingToCategory("SAST", "some unknown finding type")
        assertEquals("A05", result) // SAST primary categories: A05, A04, A06, A08, A10 — first is A05
    }
}
