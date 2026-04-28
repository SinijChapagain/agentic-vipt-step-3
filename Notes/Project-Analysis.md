# Agentic VIPT — Project Analysis Report

**Version:** 0.1.0-SNAPSHOT  
**Generated:** Based on current codebase and [Agentic VIPT.md](Agentic%20VIPT.md)

---

## 1. Executive Summary

Agentic VIPT is a Kotlin-based security automation workflow that applies the OWASP Top 10:2025 risk taxonomy to web applications through a **VIPT** pipeline: **V**alidate → **I**dentify → **P**rioritize → **T**reat. The project uses the JetBrains **Koog** framework to orchestrate AI agents that perform security assessments, map findings to OWASP categories, prioritize risks, and produce remediation guidance.

**Current state:** Foundation (Phase 1) scaffold is in place. Project builds successfully but contains only stub implementations. No agents, tools, or workflow logic are yet implemented.

---

## 2. Project Overview

| Attribute | Value |
|-----------|-------|
| **Purpose** | Repeatable, audit-friendly security loop for web apps aligned with OWASP Top 10:2025 |
| **Architecture** | Workflow-first, multi-agent (8 agents), tool-augmented |
| **Stack** | Kotlin 2.2.10, JVM 17, Koog 0.6.2, Gradle 8.11 |
| **Package** | `ai.vipt` |
| **Entry Point** | `ai.vipt.MainKt` |

---

## 3. Technology Stack

### 3.1 Core Dependencies

| Dependency | Version | Purpose |
|------------|---------|---------|
| `ai.koog:koog-agents` | 0.6.2 | AI agent framework, tools, workflows |
| `kotlinx-coroutines-core` | 1.8.1 | Async/concurrent execution |
| `kotlin-test-junit5` | — | Testing |
| `junit-jupiter` | 5.10.3 | Unit tests |

### 3.2 Prerequisites

- **Java 17+**
- **Gradle** 8.11 (wrapper included)
- **LLM API key** (OpenAI, Anthropic, Google, Bedrock, Ollama, etc.)

### 3.3 Build & Tooling

- **Build:** Gradle with Kotlin DSL (`build.gradle.kts`)
- **Repositories:** Maven Central
- **Kotlin:** 2.2.10 (required for Koog compatibility)
- **JVM target:** 17

---

## 4. Project Structure

```
Agentic VIPT/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew / gradle/wrapper/
├── .gitignore
├── src/
│   ├── main/kotlin/ai/vipt/
│   │   ├── Main.kt                 # Entry point (stub)
│   │   ├── agents/                 # 8 agent stubs
│   │   ├── tools/                  # 5 tool stubs
│   │   ├── models/                 # 3 model stubs
│   │   ├── orchestration/         # ViptWorkflow.kt (stub)
│   │   └── config/                # AppConfig.kt (stub)
│   └── test/kotlin/ai/vipt/       # Minimal test
├── data/
│   ├── owasp/                     # OWASP knowledge pack (empty)
│   └── playbooks/                 # Remediation playbooks (empty)
├── config/
│   └── sample.yaml                # Config template
├── runbooks/                      # Operational runbooks
│   └── README.md
└── Notes/
    ├── Agentic VIPT.md
    ├── Project-Analysis.md        # This document
    └── Feature-Analysis.md
```

---

## 5. Architecture Analysis

### 5.1 Agent Roles (8 Total)

| Agent | Role | Status |
|-------|------|--------|
| OWASP Risk Curator | Pull/refresh OWASP Top 10 data | Stub |
| App Context Collector | Gather app metadata, SBOM, logs | Stub |
| Validator (V) | Validate inputs, establish guardrails | Stub |
| Identifier (I) | Run scans, map to OWASP A01–A10 | Stub |
| Prioritizer (P) | Risk-rank findings, assign SLAs | Stub |
| Treatment (T) | Remediation, tickets, PR drafts | Stub |
| Verifier | Re-run checks post-fix | Stub |
| Reporter | Dashboards, reports, evidence packs | Stub |

### 5.2 Tool Connectors (Planned)

| Tool | Purpose |
|------|---------|
| RepoTool | Read code, configs |
| SBOMTool | Generate/parse SBOM |
| SASTTool, DASTTool, DependencyTool | Security scanners |
| LogQueryTool | SIEM, traces |
| TicketTool | Jira integration |
| PRTool | Git hosting (PR drafts) |
| PolicyTool | Security standards, exceptions |

**Current:** Only `SastTool`, `DastTool`, `DependencyTool`, `SbomTool`, `TicketTool` stubs exist.

### 5.3 Data Models (Planned)

- **Finding** — `findingId`, `owaspCategory`, `summary`, `evidence`, `affectedAssets`, `confidence`
- **AppProfile** — Validated scope, targets, tech stack
- **RiskScore** — Severity, exploitability, blast radius, etc.

---

## 6. Current Implementation State

### 6.1 Implemented

- [x] Gradle Kotlin project scaffold
- [x] Package structure (`ai.vipt`)
- [x] Agent, tool, model, orchestration, config placeholders
- [x] Config template (`config/sample.yaml`)
- [x] Runbooks directory
- [x] Main entry point (prints message only)
- [x] Basic unit test
- [x] Successful `./gradlew build`

### 6.2 Not Implemented

- [ ] Koog agent host (CLI or service)
- [ ] Any Koog tool implementation
- [ ] VIPT workflow orchestration
- [ ] OWASP 2025 knowledge pack
- [ ] Scanner integrations (SAST, DAST, dependency)
- [ ] Ticketing/PR integrations
- [ ] Reports or dashboards

---

## 7. Risk Assessment

| Risk | Severity | Mitigation |
|------|----------|------------|
| Koog API changes | Medium | Pin versions; follow Koog release notes |
| LLM cost/latency | Medium | Use caching, smaller models for simple steps |
| Security of agent output | High | No auto-merge; human approval for changes |
| Scanner integration complexity | Medium | Start with dependency scan (simplest) |
| OWASP content drift | Low | Curator agent to refresh from owasp.org |

---

## 8. Recommendations

1. **Phase 1 completion:** Implement a minimal Koog “hello agent + one tool” (e.g., `RepoTool` reading a config file).
2. **OWASP pack:** Add `data/owasp/` JSON with A01–A10 categories and signal mappings.
3. **Validator + Identifier first:** Begin with ValidatorAgent and IdentifierAgent using dependency scan.
4. **Config loading:** Implement `AppConfig` to load from `config/sample.yaml` and env vars.
5. **Incremental delivery:** Target “VIPT runs end-to-end on one target app” as first milestone.

---

## 9. References

- [Koog Documentation](https://docs.koog.ai)
- [Koog GitHub](https://github.com/JetBrains/koog)
- [OWASP Top 10](https://owasp.org/Top10/)
- [Agentic VIPT Action Plan](Agentic%20VIPT.md)
