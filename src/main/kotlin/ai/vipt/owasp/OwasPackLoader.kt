package ai.vipt.owasp

import org.yaml.snakeyaml.Yaml
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.util.regex.Pattern

/**
 * Loads the OWASP Top 10:2025 knowledge pack from data/owasp/.
 * Used by Identifier agent to map findings to OWASP categories.
 */
object OwasPackLoader {

    private const val CATEGORIES_PATH = "data/owasp/categories.yaml"
    private const val SIGNAL_MAPPINGS_PATH = "data/owasp/signal-mappings.yaml"

    private var cachedPack: OwasPack? = null

    /**
     * Load the OWASP pack from data/owasp/. Caches on first load.
     * Base path is resolved from working directory.
     */
    fun load(baseDir: Path = Paths.get(System.getProperty("user.dir"))): OwasPack? {
        cachedPack?.let { return it }
        val pack = loadUncached(baseDir)
        cachedPack = pack
        return pack
    }

    /**
     * Force reload (e.g., after Curator agent refreshes from owasp.org).
     */
    fun invalidateCache() {
        cachedPack = null
    }

    private fun loadUncached(baseDir: Path): OwasPack? {
        return try {
            val categories = loadCategories(baseDir) ?: return null
            val signalMappings = loadSignalMappings(baseDir) ?: return null
            OwasPack(
                version = "2025",
                categories = categories,
                signalMappings = signalMappings
            )
        } catch (e: Exception) {
            null
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun loadCategories(baseDir: Path): List<OwasCategory>? {
        val path = baseDir.resolve(CATEGORIES_PATH)
        if (!Files.exists(path) || !Files.isRegularFile(path)) return null
        val yaml = Yaml()
        val map = yaml.load<Map<String, Any>>(Files.readString(path)) ?: return null
        val cats = map["categories"] as? List<Map<String, Any>> ?: return null
        return cats.mapNotNull { parseCategory(it) }
    }

    private fun parseCategory(map: Map<String, Any>): OwasCategory? {
        val id = map["id"] as? String ?: return null
        val name = map["name"] as? String ?: return null
        val description = map["description"] as? String ?: ""
        val typicalSignals = (map["typicalSignals"] as? List<*>)
            ?.filterIsInstance<String>()
            ?: emptyList()
        return OwasCategory(
            id = id,
            name = name,
            description = description,
            typicalSignals = typicalSignals
        )
    }

    @Suppress("UNCHECKED_CAST")
    private fun loadSignalMappings(baseDir: Path): SignalMappings? {
        val path = baseDir.resolve(SIGNAL_MAPPINGS_PATH)
        if (!Files.exists(path) || !Files.isRegularFile(path)) return null
        val yaml = Yaml()
        val map = yaml.load<Map<String, Any>>(Files.readString(path)) ?: return null
        val scanMaps = map["scanTypeMappings"] as? Map<String, Any> ?: emptyMap()
        val logMaps = map["logPatternMappings"] as? List<Map<String, Any>> ?: emptyList()

        val scanTypeMappings = scanMaps.mapValues { (_, v) ->
            val m = v as? Map<String, Any> ?: return@mapValues ScanTypeMapping(emptyList(), emptyList())
            val primary = (m["primaryCategories"] as? List<*>)
                ?.filterIsInstance<String>()
                ?: emptyList()
            val patterns = (m["findingTypePatterns"] as? List<*>)
                ?.mapNotNull { it as? Map<String, Any> }
                ?.mapNotNull { p ->
                    val pat = p["pattern"] as? String ?: return@mapNotNull null
                    val cat = p["category"] as? String ?: return@mapNotNull null
                    PatternMapping(Pattern.compile(pat, Pattern.CASE_INSENSITIVE), cat)
                }
                ?: emptyList()
            ScanTypeMapping(primary, patterns)
        }

        val logPatternMappings = logMaps.mapNotNull { m ->
            val pattern = m["pattern"] as? String ?: return@mapNotNull null
            val category = m["category"] as? String ?: return@mapNotNull null
            LogPatternMapping(
                pattern = Pattern.compile(pattern, Pattern.CASE_INSENSITIVE),
                category = category,
                description = m["description"] as? String
            )
        }

        return SignalMappings(
            scanTypeMappings = scanTypeMappings,
            logPatternMappings = logPatternMappings
        )
    }
}

/**
 * In-memory OWASP pack: categories + signal mappings.
 */
data class OwasPack(
    val version: String,
    val categories: List<OwasCategory>,
    val signalMappings: SignalMappings
) {
    fun getCategoryById(id: String): OwasCategory? = categories.find { it.id.equals(id, ignoreCase = true) }

    fun mapFindingToCategory(
        scanType: String?,
        findingType: String?,
        rawText: String? = null
    ): String? {
        val text = (findingType ?: "") + " " + (rawText ?: "")
        if (text.isBlank()) return null

        // 1. Check scan-type-specific pattern matches
        scanType?.let { st ->
            signalMappings.scanTypeMappings[st]?.findingTypePatterns?.forEach { pm ->
                if (pm.pattern.matcher(text).find()) return pm.category
            }
        }

        // 2. Check log pattern matches (if no scan type or no match)
        for (lp in signalMappings.logPatternMappings) {
            if (lp.pattern.matcher(text).find()) return lp.category
        }

        // 3. Fall back to primary category for scan type
        scanType?.let { st ->
            signalMappings.scanTypeMappings[st]?.primaryCategories?.firstOrNull()?.let { return it }
        }

        return null
    }
}

data class SignalMappings(
    val scanTypeMappings: Map<String, ScanTypeMapping>,
    val logPatternMappings: List<LogPatternMapping>
)

data class ScanTypeMapping(
    val primaryCategories: List<String>,
    val findingTypePatterns: List<PatternMapping>
)

data class PatternMapping(
    val pattern: Pattern,
    val category: String
)

data class LogPatternMapping(
    val pattern: Pattern,
    val category: String,
    val description: String?
)
