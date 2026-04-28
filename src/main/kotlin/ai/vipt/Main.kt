package ai.vipt

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.core.tools.reflect.tools
import ai.koog.agents.features.eventHandler.feature.handleEvents
import ai.koog.prompt.executor.clients.ConnectionTimeoutConfig
import ai.koog.prompt.executor.clients.anthropic.AnthropicModels
import ai.koog.prompt.executor.clients.openai.OpenAIModels
import ai.koog.prompt.executor.llms.all.simpleAnthropicExecutor
import ai.koog.prompt.executor.llms.all.simpleOpenAIExecutor
import ai.koog.prompt.executor.llms.SingleLLMPromptExecutor
import ai.koog.prompt.executor.ollama.client.OllamaClient
import ai.koog.prompt.llm.LLMCapability
import ai.koog.prompt.llm.LLModel
import ai.koog.prompt.llm.LLMProvider
import ai.koog.prompt.executor.model.PromptExecutor
import ai.koog.prompt.streaming.StreamFrame
import ai.vipt.config.AgentConfigLoader
import ai.vipt.tools.DependencyTool
import ai.vipt.tools.IdentifierTool
import ai.vipt.tools.OwasTool
import ai.vipt.tools.RepoTool
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonPrimitive

private data class LlmSetup(
    val promptExecutor: PromptExecutor,
    val llmModel: LLModel
)

/**
 * Agentic VIPT workflow entry point.
 * VIPT = Validate → Identify → Prioritize → Treat
 *
 * Step 1: Hello Agent + RepoTool — CLI host for Koog agent with config reading capability.
 *
 * Config is loaded from config/sample.yaml (provider, model). API keys come from env.
 * Use --args="query" for single-query mode when stdin is not available.
 */
fun main(args: Array<String>) = runBlocking {
    val configPath = "config/sample.yaml"
    val agentConfig = AgentConfigLoader.load(configPath)
    val llmConfig = agentConfig?.llm

    // Provider: env LLM_PROVIDER overrides config
    val provider = System.getenv("LLM_PROVIDER")?.lowercase()
        ?: llmConfig?.provider?.lowercase()
    val openaiKey = System.getenv("OPENAI_API_KEY")
    val anthropicKey = System.getenv("ANTHROPIC_API_KEY")

    val setup = buildLlmSetup(
        provider = provider,
        modelFromConfig = llmConfig?.model,
        ollamaBaseUrl = llmConfig?.ollamaBaseUrl ?: "http://localhost:11434",
        openaiKey = openaiKey,
        anthropicKey = anthropicKey
    )

    val agent = AIAgent(
        promptExecutor = setup.promptExecutor,
        llmModel = setup.llmModel,
        systemPrompt = """
            You are a security workflow assistant for the Agentic VIPT project.
            You can read config (readRepoConfig), query OWASP Top 10:2025 (listCategories, getCategory, mapFindingToCategory), scan dependencies (scanDependencies), and run the Identify stage (runIdentify).
            When the user asks to "run identify", "scan dependencies", or "identify findings", use runIdentify to get findings mapped to OWASP categories. For raw dependency scan only, use scanDependencies.
            When you call listCategories, readRepoConfig, or runIdentify, your final response MUST include the full tool output, not just a one-line summary.
            Answer concisely for other questions.
        """.trimIndent(),
        toolRegistry = ToolRegistry { tools(RepoTool()) } + ToolRegistry { tools(OwasTool()) } +
            ToolRegistry { tools(DependencyTool()) } + ToolRegistry { tools(IdentifierTool()) },
        maxIterations = 10
    ) {
        // Progress indicators: agent/LLM/tool events fire during run.
        // Note: Token-by-token streaming requires a custom strategy with nodeLLMRequestStreamingAndSendResults;
        // the default strategy uses non-streaming LLM calls, so onLLMStreamingFrameReceived does not fire.
        handleEvents {
            onAgentStarting {
                print("\n⏳ Agent started... ")
                System.out.flush()
            }
            onLLMCallStarting {
                print("\nCalling LLM... ")
                System.out.flush()
            }
            onToolCallStarting { ctx ->
                print("\n🔧 Calling ${ctx.toolName}... ")
                System.out.flush()
            }
            onToolCallCompleted { ctx ->
                println("done.")
                // Surface tool output so user sees full data (listCategories, readRepoConfig, etc.)
                ctx.toolResult?.let { result ->
                    val text = when (result) {
                        is JsonPrimitive -> result.content.takeIf { it.isNotBlank() }
                        else -> result.toString().takeIf { it.isNotBlank() }
                    }
                    text?.let {
                        println(it)
                        System.out.flush()
                    }
                }
                System.out.flush()
            }
            onLLMStreamingFrameReceived { ctx ->
                (ctx.streamFrame as? StreamFrame.Append)?.let {
                    print(it.text)
                    System.out.flush()
                }
            }
            onLLMStreamingCompleted {
                println()
                System.out.flush()
            }
        }
    }

    val effectiveProvider = provider ?: "auto"
    println("Agentic VIPT - Hello Agent (LLM: $effectiveProvider, model: ${setup.llmModel.id})")
    println("Ask about config, OWASP categories, \"Run identify\", or \"List OWASP Top 10\" (or 'exit' to quit)")
    println()

    // Single-query mode: ./gradlew run --args="What's in config?"
    val singleQuery = args.joinToString(" ").trim().takeIf { it.isNotBlank() }
    if (singleQuery != null) {
        println("You: $singleQuery")
        print("Agent: ")
        System.out.flush()
        val result = agent.run(singleQuery)
        if (result.isNotBlank()) println(result) else println()
        return@runBlocking
    }

    // Interactive REPL
    while (true) {
        print("You: ")
        val input = readlnOrNull()?.trim()
        if (input == null) {
            println("(Non-interactive mode — stdin not available. Use: ./gradlew run --args=\"Your question\")")
            break
        }
        if (input.equals("exit", ignoreCase = true)) break
        if (input.isBlank()) continue

        val result = agent.run(input)
        println("Agent: $result")
        println()
    }
}

private fun buildLlmSetup(
    provider: String?,
    modelFromConfig: String?,
    ollamaBaseUrl: String,
    openaiKey: String?,
    anthropicKey: String?
): LlmSetup {
    val effectiveProvider = when {
        provider == "ollama" || (provider == null && openaiKey.isNullOrBlank() && anthropicKey.isNullOrBlank()) -> "ollama"
        provider == "anthropic" || (provider == null && anthropicKey != null && openaiKey.isNullOrBlank()) -> "anthropic"
        provider == "openai" || provider == null || openaiKey != null -> "openai"
        else -> error("Unknown LLM_PROVIDER: $provider. Use: openai | anthropic | ollama")
    }

    return when (effectiveProvider) {
        "ollama" -> {
            val modelId = modelFromConfig ?: "llama3.2"
            // Extended timeout (60 min) for slow local models like Qwen2.5:7B with tool use
            val timeoutConfig = ConnectionTimeoutConfig(
                requestTimeoutMillis = 60 * 60 * 1000L,
                connectTimeoutMillis = 30 * 1000L,
                socketTimeoutMillis = 60 * 60 * 1000L
            )
            val ollamaClient = OllamaClient(
                baseUrl = ollamaBaseUrl,
                timeoutConfig = timeoutConfig
            )
            val executor = SingleLLMPromptExecutor(ollamaClient)
            val model = LLModel(
                provider = LLMProvider.Ollama,
                id = modelId,
                capabilities = listOf(LLMCapability.Completion, LLMCapability.Tools, LLMCapability.Temperature),
                contextLength = 128_000L
            )
            LlmSetup(executor, model)
        }
        "anthropic" -> {
            val key = anthropicKey ?: error("ANTHROPIC_API_KEY is required for anthropic provider")
            LlmSetup(simpleAnthropicExecutor(key), AnthropicModels.Sonnet_4)
        }
        "openai" -> {
            val key = openaiKey ?: error("OPENAI_API_KEY is required for openai provider")
            LlmSetup(simpleOpenAIExecutor(key), OpenAIModels.Chat.GPT4o)
        }
        else -> error("Unknown provider: $effectiveProvider")
    }
}
