package ai.vipt.tools

import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.reflect.ToolSet
import java.nio.file.Files
import java.nio.file.Paths

/**
 * Tools for reading repository configuration files.
 * Used by the Hello Agent to read config contents.
 */
@LLMDescription("Tools for reading repository configuration files")
class RepoTool : ToolSet {

    /**
     * Read the contents of a repository config file.
     * Path is resolved relative to the current working directory (or project root).
     */
    @Tool
    @LLMDescription("Read the contents of a repository config file")
    fun readRepoConfig(
        @LLMDescription("Path to config file, e.g. config/sample.yaml")
        configPath: String
    ): String {
        return try {
            val baseDir = Paths.get(System.getProperty("user.dir")).toAbsolutePath()
            val resolvedPath = baseDir.resolve(configPath).normalize().toAbsolutePath()
            if (!resolvedPath.startsWith(baseDir)) {
                return "Error: Path traversal not allowed: $configPath"
            }
            if (!Files.exists(resolvedPath)) {
                return "Error: File not found: $configPath"
            }
            if (!Files.isRegularFile(resolvedPath)) {
                return "Error: Not a regular file: $configPath"
            }
            Files.readString(resolvedPath)
        } catch (e: java.io.IOException) {
            "Error: Could not read file: ${e.message}"
        }
    }
}