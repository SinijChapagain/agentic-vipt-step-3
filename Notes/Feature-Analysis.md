# Agentic VIPT — Feature Analysis Report

**Version:** 0.1.0-SNAPSHOT  
**Source:** [Agentic VIPT.md](Agentic%20VIPT.md) and project specification

---

## 1. Feature Overview

This report catalogs features for the Agentic VIPT workflow, organized by implementation phase and dependency.

---

## 2. Features by Phase

### Phase 1 — Foundation

| ID | Feature | Description | Priority | Status |
|----|---------|-------------|----------|--------|
| F1.1 | Kotlin project scaffold | Gradle + Kotlin DSL, package structure | P0 | Done |
| F1.2 | Koog agent host | CLI or service to run agents | P0 | Done |
| F1.3 | Tool interfaces + stubs | Repo, SBOM, SAST, DAST, Dependency, Ticket | P0 | Stubs only |
| F1.4 | Minimal VIPT orchestration | V → I → P → T workflow skeleton | P0 | Pending |
| F1.5 | Koog strategy graph | Nodes and edges for VIPT stages | P0 | Pending |
| F1.6 | Config loading | Load from YAML + env | P1 | Pending |

### Phase 2 — OWASP 2025 Knowledge Pack

| ID | Feature | Description | Priority | Status |
|----|---------|-------------|----------|--------|
| F2.1 | OWASP A01–A10 category list | Embedded category definitions | P0 | Done |
| F2.2 | Signal mappings | Map scan types, log patterns to OWASP categories | P0 | Done |
| F2.3 | Curator agent | Refresh from owasp.org/Top10 (periodic/on-demand) | P1 | Pending |
| F2.4 | OWASP pack storage | `data/owasp/` JSON/YAML | P0 | Done |

### Phase 3 — Evidence Collection + Identification

| ID | Feature | Description | Priority | Status |
|----|---------|-------------|----------|--------|
| F3.1 | SAST tool adapter | Integrate SAST scanner, normalize output | P0 | Stub |
| F3.2 | DAST tool adapter | Integrate DAST scanner, normalize output | P0 | Stub |
| F3.3 | Dependency scan tool | Scan dependencies, map to A03/A08 | P0 | Done |
| F3.4 | Evidence normalization schema | `findingId`, `owaspCategory`, `summary`, `evidence`, `affectedAssets`, `confidence` | P0 | Done |
| F3.5 | Identifier agent | Run scans, map findings to OWASP | P0 | Done |
| F3.6 | Parallel scan execution | SAST, DAST, dependency in parallel | P1 | Pending |

### Phase 4 — Prioritization Engine

| ID | Feature | Description | Priority | Status |
|----|---------|-------------|----------|--------|
| F4.1 | Scoring model | Configurable weights (severity, exploitability, blast radius, etc.) | P0 | Pending |
| F4.2 | Policy rules | e.g., “internet-exposed auth bypass = Critical” | P0 | Pending |
| F4.3 | SLA assignment | Critical 48h, High 7d, Medium 30d, Low 90d | P0 | Pending |
| F4.4 | Ticket creation | Output to ticketing system (Jira) | P1 | Pending |
| F4.5 | Prioritizer agent | Risk-rank findings, produce backlog | P0 | Stub |

### Phase 5 — Treatment Automation

| ID | Feature | Description | Priority | Status |
|----|---------|-------------|----------|--------|
| F5.1 | Remediation playbooks | Per OWASP category (A01–A10) in `data/playbooks/` | P0 | Pending |
| F5.2 | PR draft generation | Suggest PRs, never auto-merge | P1 | Pending |
| F5.3 | Fix guidance | Code-level + config changes | P0 | Pending |
| F5.4 | Verification loop | Re-scan only what changed | P1 | Pending |
| F5.5 | Treatment agent | Generate remediation, tickets, tests | P0 | Stub |
| F5.6 | Verifier agent | Re-run checks post-fix | P1 | Stub |

### Phase 6 — Reporting & Operations

| ID | Feature | Description | Priority | Status |
|----|---------|-------------|----------|--------|
| F6.1 | OWASP Top 10 posture report | Weekly by category | P1 | Pending |
| F6.2 | Trend metrics | Time-to-fix, reopen rate, root causes | P2 | Pending |
| F6.3 | Audit-ready evidence packs | Structured export for compliance | P1 | Pending |
| F6.4 | Operational runbooks | How to respond to agent output | P1 | Placeholder |
| F6.5 | Reporter agent | Dashboards, summaries, evidence | P1 | Stub |

---

## 3. Cross-Cutting Features

| ID | Feature | Affects | Notes |
|----|---------|---------|-------|
| FC.1 | Guardrails | V, T | No auto-merge, no prod changes without approval |
| FC.2 | Secrets handling | V, config | API keys, scanner creds via env |
| FC.3 | Structured output | All agents | Koog structured output for `Finding`, `AppProfile`, `RiskScore` |
| FC.4 | A2A protocol | Curator, Reporter | Optional; for scheduled/independent agents |

---

## 4. Feature Dependency Map

```mermaid
flowchart TD
    subgraph Phase1 [Phase 1]
        F1_1[F1.1 Scaffold]
        F1_2[F1.2 Agent Host]
        F1_3[F1.3 Tools]
        F1_4[F1.4 Orchestration]
    end

    subgraph Phase2 [Phase 2]
        F2_1[F2.1 OWASP List]
        F2_2[F2.2 Mappings]
        F2_3[F2.3 Curator]
    end

    subgraph Phase3 [Phase 3]
        F3_1[F3.1–3.3 Scanners]
        F3_4[F3.4 Schema]
        F3_5[F3.5 Identifier]
    end

    subgraph Phase4 [Phase 4]
        F4_1[F4.1–4.3 Scoring]
        F4_4[F4.4 Ticketing]
        F4_5[F4.5 Prioritizer]
    end

    subgraph Phase5 [Phase 5]
        F5_1[F5.1 Playbooks]
        F5_5[F5.5 Treatment]
        F5_6[F5.6 Verifier]
    end

    subgraph Phase6 [Phase 6]
        F6_5[F6.5 Reporter]
    end

    F1_1 --> F1_2
    F1_2 --> F1_3 --> F1_4
    F2_1 --> F2_2 --> F2_3
    F1_4 --> F3_1
    F2_2 --> F3_5
    F3_1 --> F3_4 --> F3_5
    F3_5 --> F4_1 --> F4_5
    F4_4 --> F4_5
    F4_5 --> F5_1 --> F5_5
    F5_5 --> F5_6
    F4_5 --> F6_5
```

---

## 5. Recommended Implementation Order

| Step | Feature(s) | Rationale |
|------|------------|-----------|
| 1 | F1.2, F1.3 (one tool) | “Hello agent + one tool” validates Koog setup |
| 2 | F2.1, F2.2, F2.4 | OWASP pack is required for mapping |
| 3 | F3.3, F3.4, F3.5 | Dependency scan is simplest; unblocks Identifier |
| 4 | F3.1, F3.2, F3.6 | SAST + DAST + parallel scans (Phase 3 completion) |
| 5 | F1.4, F1.5 | Wire VIPT orchestration |
| 6 | F4.1–F4.5 | Prioritization + ticket creation |
| 7 | F5.1, F5.5 | Playbooks + Treatment agent |
| 8 | F5.6, F6.5 | Verifier + Reporter |

Step-wise implementation plans and notes live in [Notes/Implementation/](Implementation/README.md).

---

## 6. Definition of Done (per Feature)

A feature is “done” when:

- [ ] Code is implemented (not stub)
- [ ] Unit tests exist where applicable
- [ ] Config/env documented if needed
- [ ] Aligns with DoD in [Agentic VIPT.md](Agentic%20VIPT.md): VIPT end-to-end, OWASP mapping, prioritized backlog, treatment outputs, reports

---

## 7. Feature Summary Metrics

| Metric | Count |
|--------|-------|
| Total features | 35 |
| Implemented | 8 (F1.1, F1.2, F2.1, F2.2, F2.4, F3.3, F3.4, F3.5) |
| Stubs only | 13 |
| Pending | 12 |
| P0 (must-have) | 22 |
| P1 (should-have) | 11 |
| P2 (nice-to-have) | 1 |
