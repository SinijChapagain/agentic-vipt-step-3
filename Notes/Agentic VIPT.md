# Action Plan: Agentic **VIPT** Workflow (Koog + Kotlin) for the **Latest OWASP Top 10 (2025)**

## Prerequisites
- **Java 17+** (required by Koog)
- **Gradle** (Kotlin DSL) or Maven
- **Koog** dependency: `ai.koog:koog-agents` from [Maven Central](https://mvnrepository.com/artifact/ai.koog/koog-agents)
- **LLM API key** (OpenAI, Anthropic, Google, or local Ollama)

---

## 0) Goal and Scope
Build an agentic workflow in **Koog (Kotlin)** that continuously ingests the **OWASP Top 10:2025** risk list and drives a repeatable security loop for your web apps using a **VIPT** pipeline:

**VIPT = Validate → Identify → Prioritize → Treat**  
(You can rename stages if your org uses a different meaning, but the automation structure stays the same.)

**OWASP Top 10:2025 risks (A01–A10):**  
- A01 Broken Access Control, 
- A02 Security Misconfiguration, 
- A03 Software Supply Chain Failures,
- A04 Cryptographic Failures, 
- A05 Injection, 
- A06 Insecure Design, 
- A07 Authentication Failures, 
- A08 Software or Data Integrity Failures, 
- A09 Security Logging and Alerting Failures, 
- A10 Mishandling of Exceptional Conditions

---

## 1) Reference Architecture (Koog-first)
[Koog](https://docs.koog.ai) is a JetBrains Kotlin framework for building AI agents with a type-safe Kotlin DSL, tools, workflows, and integrations. See [Koog GitHub](https://github.com/JetBrains/koog) and [docs.koog.ai](https://docs.koog.ai).

### 1.1 Agent Roles (recommended)
Design your system as a small "team" of agents:

1. **OWASP Risk Curator Agent**
   - Pulls OWASP Top 10:2025 list + short descriptions (and updates when OWASP changes content). Source: [owasp.org/Top10](https://owasp.org/Top10/).
2. **App Context Collector Agent**
   - Collects app metadata: endpoints, auth flows, tech stack, deployments, dependencies (SBOM), logs/alerts, etc.
3. **Validator Agent (V)**
   - Ensures inputs are complete and trustworthy (e.g., SBOM present, repo accessible, scan configs valid).
4. **Identifier Agent (I)**
   - Runs checks/scans and maps evidence to OWASP categories (A01–A10).
5. **Prioritizer Agent (P)**
   - Risk-ranks findings using severity + exploitability + business impact + exposure + confidence.
6. **Treatment Agent (T)**
   - Creates remediation guidance, tickets/PR suggestions, compensating controls, and test plans.
7. **Verifier Agent**
   - Re-runs targeted checks to confirm fixes (and prevents regressions).
8. **Reporter Agent**
   - Produces dashboards + weekly summaries + audit-ready evidence packs.

### 1.2 Tooling "Connectors" (Koog Tools)
Implement each external action as a Koog "tool," for example:
- `RepoTool` (read code, configs)
- `SBOMTool` (generate/parse SBOM)
- `SASTTool`, `DASTTool`, `DependencyScanTool`
- `LogQueryTool` (SIEM, traces)
- `TicketTool` (Jira)
- `PRTool` (Git hosting)
- `PolicyTool` (security standards / exception workflows)

---

## 2) VIPT Workflow Definition (what happens in each stage)

### Stage V — Validate (Input & Guardrails)
**Outputs:** validated app profile + scan plan
- Confirm scope: targets, environments, auth method, data sensitivity, compliance needs
- Confirm artifacts: SBOM, dependency manifests, deploy descriptors, API spec, logs access
- Establish guardrails:
  - do-not-touch production without approvals
  - secrets handling policy
  - "no auto-merge" policy (agent can propose PRs, humans approve)

**Acceptance criteria**
- 100% required inputs present (or explicitly waived with reason)
- Scan plan generated and approved

---

### Stage I — Identify (Find & Map to OWASP A01–A10)
**Outputs:** normalized findings (evidence + mapping)
- Run automated checks, then map each finding to the OWASP 2025 category:
  - **A01 Broken Access Control**: RBAC/ABAC gaps, IDOR patterns, privilege escalation
  - **A02 Security Misconfiguration**: insecure headers, overly permissive CORS, debug flags, default creds
  - **A03 Supply Chain Failures**: vulnerable deps, compromised packages, missing provenance/signing
  - **A04 Cryptographic Failures**: weak TLS, bad key mgmt, insecure algorithms, missing encryption
  - **A05 Injection**: SQL/NoSQL/OS/LDAP/template injection
  - **A06 Insecure Design**: missing threat modeling, insecure workflows, lack of abuse-case handling
  - **A07 Authentication Failures**: MFA gaps, weak session mgmt, token misuse
  - **A08 Software/Data Integrity Failures**: CI/CD integrity, deserialization, unsigned artifacts
  - **A09 Logging/Alerting Failures**: missing audit logs, weak detection, no actionable alerts
  - **A10 Mishandling of Exceptional Conditions**: error leakage, unhandled exceptions, unsafe fallbacks

**Acceptance criteria**
- Each finding has: category, evidence, reproduction, confidence

---

### Stage P — Prioritize (Rank & Decide)
**Outputs:** prioritized backlog + SLA targets
Use a consistent rubric:
- Severity (CVSS or internal)
- Exploitability (internet-exposed? auth required?)
- Blast radius (data, money movement, admin actions)
- Prevalence (how many endpoints/services affected)
- Confidence (proof quality)
- Fix cost/effort

**Acceptance criteria**
- Top risks clearly identified per OWASP category
- SLA/timeline assigned (e.g., Critical 48h, High 7d, Medium 30d, Low 90d)

---

### Stage T — Treat (Fix, Compensate, Prevent)
**Outputs:** remediation plan + PR/tickets + tests
- Generate:
  - code-level fix guidance
  - config changes (headers, CORS, TLS)
  - dependency upgrades + provenance checks (A03/A08)
  - test additions (security unit tests, regression DAST routes)
  - monitoring/alerting improvements (A09)
- Create tickets + (optional) PR drafts; require human approval.

**Acceptance criteria**
- Each prioritized item has: fix owner, steps, test/verify method, rollback plan

---

## 3) Implementation Plan (phased, practical)

### Phase 1 — Foundation (Koog project + workflow skeleton)
**Deliverables**
- Kotlin project scaffold (Gradle)
- Koog agent host (CLI or service)
- Tool interfaces + stubs
- Minimal VIPT orchestration: V → I → P → T

**Notes**
- Use Koog's agent/workflow constructs and keep tools pure and testable.

---

### Phase 2 — OWASP 2025 Knowledge Pack
**Deliverables**
- Embedded "OWASP 2025 pack":
  - categories A01–A10 list
  - mappings to typical signals (scan types, log patterns)
- Curator agent that can refresh from [OWASP Top 10 source](https://owasp.org/Top10/) (periodic sync or on-demand)

---

### Phase 3 — Evidence Collection + Identification
**Deliverables**
- SAST/DAST/dependency scan tool adapters
- Evidence normalization schema:
  - `findingId`, `owaspCategory`, `summary`, `evidence`, `affectedAssets`, `confidence`

---

### Phase 4 — Prioritization Engine
**Deliverables**
- Scoring model (configurable weights)
- Policy rules (e.g., "internet-exposed auth bypass = Critical")
- Output to ticketing system

---

### Phase 5 — Treatment Automation (safe-by-default)
**Deliverables**
- Remediation playbooks per OWASP category
- PR suggestions (drafts), never auto-merge
- Verification loop (re-scan only what changed)

---

### Phase 6 — Reporting & Operations
**Deliverables**
- Weekly OWASP Top 10 posture report (by category)
- Trend metrics: time-to-fix, reopen rate, recurring root causes
- Runbooks + "how to respond to agent output"

---

## 4) Suggested Repo Structure
- `agents/`
  - `OwasRiskCuratorAgent.kt`
  - `AppContextCollectorAgent.kt`
  - `ValidatorAgent.kt`
  - `IdentifierAgent.kt`
  - `PrioritizerAgent.kt`
  - `TreatmentAgent.kt`
  - `VerifierAgent.kt`
  - `ReporterAgent.kt`
- `tools/`
  - `SastTool.kt`, `DastTool.kt`, `DependencyTool.kt`, `SbomTool.kt`, `TicketTool.kt`
- `models/`
  - `Finding.kt`, `AppProfile.kt`, `RiskScore.kt`
- `data/playbooks/`
  - `A01_BrokenAccessControl.md` … `A10_MishandlingExceptionalConditions.md`
- `orchestration/`
  - `ViptWorkflow.kt`
- `config/` — scanner URLs, ticketing endpoints, env config
- `runbooks/` — operational runbooks for responding to agent output

---

## 5) Definition of Done (DoD)
You can call the first iteration "done" when:
- VIPT runs end-to-end on one target app
- Findings map to OWASP 2025 categories (A01–A10)
- Prioritized backlog is created automatically
- Treatment outputs include: fix steps + tests + verification plan
- Reports are generated in a consistent, audit-friendly format

---

## 6) Next Step (what to do immediately)
1. Create a Koog "hello agent + one tool" prototype (tool can just read a repo config file).
2. Add OWASP 2025 category list + mapping table in code/data.
3. Implement **ValidatorAgent** + **IdentifierAgent** with one scanner (dependency scan is usually fastest to start).  
4. Add Prioritizer scoring + ticket creation.

---

## 7) Agentic Patterns for VIPT

Implement VIPT as a **workflow-first** system: Koog agents power each stage, but the overall V → I → P → T flow is controlled by a Koog strategy graph — not by a fully autonomous agent. Security needs deterministic, reproducible flows.

### Architecture Overview

```mermaid
flowchart LR
    subgraph vipt [VIPT Workflow]
        V[Validate]
        I[Identify]
        P[Prioritize]
        T[Treat]
    end
    V --> I --> P --> T
    V -.->|AppProfile| I
    I -.->|Findings| P
    P -.->|PrioritizedBacklog| T
```

### Recommended Patterns

| Pattern | Fit | Where Used |
|---------|-----|------------|
| **Prompt Chaining** | Very high | V → I → P → T — each stage consumes prior output |
| **Augmented LLM** | High | Each agent uses tools (SBOM, SAST, DAST, Ticket, PR) |
| **Parallelization** | High | Identify stage: SAST, DAST, dependency scans run in parallel |
| **Evaluator-Optimizer** | High | Verifier: run checks → evaluate → loop until criteria met |
| **Orchestrator-Workers** | Medium | Optional for complex apps with dynamic workloads |

### Workflow vs Autonomous Agent

| Approach | VIPT Suitability |
|----------|------------------|
| **Workflow** (prescriptive, code-defined flow) | **Preferred** — predictable, auditable |
| **Durable/autonomous agent** | **Avoid** — security needs deterministic flows |

### Koog-Specific Constructs
- **Strategy graph:** `strategy("VIPT") { ... }` with nodes per stage and edges for data flow
- **Tools:** Class-based tools (`@Tool`, `ToolSet`) for Repo, SBOM, SAST, DAST, Ticket, PR
- **A2A (Agent2Agent):** Curator/Reporter agents running independently or on a schedule
- **Structured output:** Use Koog structured output for `Finding`, `AppProfile`, `RiskScore` for consistent schemas between stages
