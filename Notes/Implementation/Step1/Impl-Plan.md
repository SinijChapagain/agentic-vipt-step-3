# Step 1 Implementation Plan: Hello Agent + One Tool

**Scope:** F1.2 (Koog agent host) + F1.3 (one tool)  
**Source:** [Feature-Analysis.md](../../Feature-Analysis.md) Section 5, [Agentic VIPT.md](../../Agentic%20VIPT.md) Next Step

---

## 1. Overview

### Goal

Create a Koog "hello agent + one tool" prototype that validates the Koog setup. The agent runs as a CLI host and can invoke a single tool that reads a repo config file. This establishes the foundational pattern for all future VIPT agents and tools.

### Feature IDs

| ID | Feature | This Step |
|----|---------|-----------|
| F1.2 | Koog agent host (CLI or service) | CLI via `Main.kt` |
| F1.3 | Tool interfaces + stubs | **One implemented tool:** RepoTool (read config) |

### Success Criteria

- Agent runs from CLI (`./gradlew run` or `java -jar`)
- Agent responds to user input using the LLM
- Agent invokes `readRepoConfig` when asked to read config (e.g. "What's in the config file?")
- RepoTool returns file contents or a clear error message
- Unit test for RepoTool passes (pure function, no LLM)

---

## 2. Prerequisites

| Prerequisite | Status |
|--------------|--------|
| Java 17+ | Required |
| Gradle 8.11 | Wrapper present |
| Koog 0.6.2 | In [build.gradle.kts](../../../build.gradle.kts) |
| LLM API key | `OPENAI_API_KEY`, `ANTHROPIC_API_KEY`, or local Ollama |
| Project scaffold | Done (F1.1) |

---

## 3. Implementation Necessities

The following must be implemented:

1. **RepoTool** — A Koog `ToolSet` with one `@Tool` method that reads a config file from the filesystem.
2. **Koog agent host** — An `AIAgent` configured with a prompt executor, LLM model, system prompt, and tool registry.
3. **CLI entry point** — `Main.kt` wires the agent and runs it with `runBlocking { agent.run(input) }`.

**Out of scope for Step 1:** Other tools (SBOM, SAST, etc.), VIPT orchestration, config loading from YAML into `AppConfig`, strategy graphs.

---

## 4. Component 1: RepoTool (Read Config)

### Location

`src/main/kotlin/ai/vipt/tools/RepoTool.kt`

### Design

- **Type:** Annotation-based tool (implements `ToolSet`)
- **Method:** `readRepoConfig(configPath: String): String`
- **Default path:** `config/sample.yaml` (relative to project root or working directory)
- **Behavior:** Read file from filesystem; return contents as `String` or error message.

### Annotations

- Class: `@LLMDescription("Tools for reading repository configuration files")`
- Method: `@Tool` + `@LLMDescription("Read the contents of a repository config file")`
- Parameter: `@LLMDescription("Path to config file, e.g. config/sample.yaml")`

### Error Handling

- File not found → return `"Error: File not found: <path>"`
- IO error → return `"Error: Could not read file: <message>"`
- Path traversal safety: resolve path relative to a base (project root or cwd); reject `../` outside base if needed (or document as trusted input for prototype).

### Implementation Notes

- Use `Paths.get(configPath)` and `Files.readString()` (Java 11+)
- For default path, resolve against `System.getProperty("user.dir")` or project root
- Keep tool pure and synchronous (no LLM calls inside tool)

---

## 5. Component 2: Koog Agent Host

### Location

`src/main/kotlin/ai/vipt/Main.kt` (or a dedicated `HelloAgentHost.kt` + wire from `Main.kt`)

### Design

- **AIAgent** with:
  - `promptExecutor` — e.g. `simpleOpenAIExecutor(apiKey)` or Ollama equivalent
  - `llmModel` — e.g. `OpenAIModels.Chat.GPT4o` or `OllamaModels.Meta.LLAMA_3_2`
  - `systemPrompt` — Instruct agent to help with repo/config and to use `readRepoConfig` when the user asks about config
  - `toolRegistry` — `ToolRegistry { tools(RepoTool()) }`
  - `maxIterations` — e.g. 10 (optional)

### System Prompt (Suggested)

```
You are a security workflow assistant for the Agentic VIPT project. You can read repository configuration files.
When the user asks about the config or wants to see config contents, use the readRepoConfig tool.
Answer concisely.
```

### CLI Flow

1. Load config from `config/sample.yaml` (provider, model, ollama baseUrl)
2. Env `LLM_PROVIDER` overrides provider if set; API keys always from env
3. Create `AIAgent` with executor, model, prompt, tool registry
4. If `--args="query"` provided: run single query and exit
5. Else: interactive REPL (stdin). If stdin unavailable, prints help and exits.

### Config vs Environment

| Source | What it provides |
|--------|------------------|
| `config/sample.yaml` | `llm.provider`, `llm.model`, `llm.ollama.baseUrl`, etc. |
| Environment | `LLM_PROVIDER` (overrides provider), `OPENAI_API_KEY`, `ANTHROPIC_API_KEY` |

Secrets (API keys) are never stored in config; only in env.

---

## 6. Dependencies

| Dependency | Status |
|------------|--------|
| `ai.koog:koog-agents` | Already in [build.gradle.kts](../../../build.gradle.kts) |
| Prompt executor | Bundled in `koog-agents`; `simpleOpenAIExecutor` from `prompt-executor-openai-client` (transitive) |
| Ollama | Add `ai.koog:prompt-executor-ollama-client` if targeting local Ollama |

**Action:** Verify `koog-agents` includes an OpenAI executor. If not, add:

```kotlin
implementation("ai.koog:prompt-executor-openai-client:0.6.2")
```

(Check Koog docs for exact module name.)

---

## 7. Config and Environment

**Primary config:** `config/sample.yaml` — defines `llm.provider`, `llm.model`, `llm.ollama.baseUrl`, etc.

| Variable | Purpose |
|----------|---------|
| `LLM_PROVIDER` | Overrides `llm.provider` from config. `openai` \| `anthropic` \| `ollama`. |
| `OPENAI_API_KEY` | OpenAI API key (required for `openai` provider) |
| `ANTHROPIC_API_KEY` | Anthropic API key (required for `anthropic` provider) |
| (Ollama) | No key needed; model name from `llm.model` (e.g. `qwen2.5:7b`) |

**Secrets:** Never stored in config. Load from `System.getenv()`.

**Single-query mode:** When stdin is not available, use `./gradlew run --args="What's in config/sample.yaml?"`

---

## 8. Test Plan

### Unit Test: RepoTool

- **File:** `src/test/kotlin/ai/vipt/tools/RepoToolTest.kt`
- **Cases:**
  1. `readRepoConfig("config/sample.yaml")` returns non-empty string when file exists
  2. `readRepoConfig("nonexistent.yaml")` returns error message containing "not found" or "Error"
- **Setup:** Use project `config/sample.yaml` as fixture; test runs from project root

### Integration Test (Optional)

- Run agent with prompt "What's in config/sample.yaml?" and assert response mentions config content (requires API key; skip in CI without key).

---

## 9. Definition of Done

- [x] RepoTool implemented in [src/main/kotlin/ai/vipt/tools/RepoTool.kt](../../../src/main/kotlin/ai/vipt/tools/RepoTool.kt)
- [x] Agent host wired in Main.kt (or dedicated module)
- [x] `./gradlew run` starts agent; user can type prompt and receive response
- [x] Agent invokes RepoTool when asked to read config
- [x] RepoTool unit tests pass
- [x] Config/env documented (this section + Main.kt comments)
- [x] Config loaded from `config/sample.yaml`; Ollama model configurable (e.g. `qwen2.5:7b`)

---

## 10. Alignment with Agentic Patterns (Prompt Chaining)

**Prompt Chaining** (Agentic VIPT.md §7) = V → I → P → T — each stage consumes prior output (AppProfile → Findings → PrioritizedBacklog → Remediation).

| Aspect | Step 1 Implementation | Prompt Chaining (Target) |
|--------|------------------------|--------------------------|
| Stages | Single agent (no VIPT stages) | V → I → P → T nodes |
| Data flow | User → Agent → Response (one hop) | Stage N output → Stage N+1 input |
| Strategy graph | Not used (explicitly out of scope) | `strategy("VIPT") { ... }` |
| Tools | RepoTool (Augmented LLM ✓) | Repo, SBOM, SAST, DAST, Ticket, PR |

**Assessment:** Step 1 is **pre-chaining by design**. It validates Koog setup (agent + tool) and establishes the **Augmented LLM** pattern (agent uses tools). It does *not* implement Prompt Chaining — that is scheduled for **F1.4/F1.5** (Step 4: Wire VIPT orchestration).

**Preparation for chaining:** The current flat REPL will be replaced by `ViptWorkflow.kt` + strategy graph in Step 4. RepoTool and the agent-host wiring pattern remain reusable.

---

## 11. References

- [Koog Basic Agents](https://docs.koog.ai/basic-agents/)
- [Koog Annotation-Based Tools](https://docs.koog.ai/annotation-based-tools/)
- [Koog Tools Overview](https://docs.koog.ai/tools-overview/)
- [Feature-Analysis.md](../../Feature-Analysis.md) — Section 5 Recommended Implementation Order
- [Agentic VIPT.md](../../Agentic%20VIPT.md) — Section 6 Next Step, Section 7 Agentic Patterns
