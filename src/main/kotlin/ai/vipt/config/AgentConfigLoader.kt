package ai.vipt.config

import org.yaml.snakeyaml.Yaml
import java.nio.file.Files
import java.nio.file.Paths

/**
 * Loads agent/LLM configuration from config/sample.yaml.
 * API keys are never stored in config — use env vars (OPENAI_API_KEY, etc.).
 */
object AgentConfigLoader {

    private const val DEFAULT_CONFIG_PATH = "config/sample.yaml"

    /**
     * Load config from the given path (relative to working directory).
     * Returns null if file does not exist or cannot be parsed.
     */
    @Suppress("UNCHECKED_CAST")
    fun load(configPath: String = DEFAULT_CONFIG_PATH): AgentConfig? {
        return try {
            val baseDir = Paths.get(System.getProperty("user.dir")).toAbsolutePath()
            val resolved = baseDir.resolve(configPath).normalize().toAbsolutePath()
            if (!Files.exists(resolved) || !Files.isRegularFile(resolved)) return null
            val yaml = Yaml()
            val map = yaml.load<Map<String, Any>>(Files.readString(resolved)) ?: return null
            parseConfig(map)
        } catch (e: Exception) {
            null
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseConfig(map: Map<String, Any>): AgentConfig? {
        val llmMap = map["llm"] as? Map<String, Any> ?: return null
        val provider = (llmMap["provider"] as? String)?.lowercase() ?: return null
        val model = llmMap["model"] as? String ?: return null

        val ollamaMap = llmMap["ollama"] as? Map<String, Any>
        val ollamaBaseUrl = ollamaMap?.get("baseUrl") as? String ?: "http://localhost:11434"

        val openaiMap = llmMap["openai"] as? Map<String, Any>
        val openaiModel = openaiMap?.get("model") as? String ?: "gpt-4o"

        val anthropicMap = llmMap["anthropic"] as? Map<String, Any>
        val anthropicModel = anthropicMap?.get("model") as? String ?: "claude-sonnet-4-20250514"

        return AgentConfig(
            llm = LlmConfig(
                provider = provider,
                model = model,
                ollamaBaseUrl = ollamaBaseUrl,
                openaiModel = openaiModel,
                anthropicModel = anthropicModel
            )
        )
    }
}

data class AgentConfig(
    val llm: LlmConfig
)

data class LlmConfig(
    val provider: String,
    val model: String,
    val ollamaBaseUrl: String,
    val openaiModel: String,
    val anthropicModel: String
)
