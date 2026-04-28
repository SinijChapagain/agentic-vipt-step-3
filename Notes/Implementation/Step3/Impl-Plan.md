# Step 3 Implementation Plan: Evidence Collection + Identifier Agent

**Scope:** F3.3, F3.4, F3.5  
**Source:** [Feature-Analysis.md](../../Feature-Analysis.md) Section 5

---

## 1. Overview

### Goal

Implement dependency scanning, evidence normalization, and the Identifier agent so the system can run checks and produce findings mapped to OWASP A01–A10. Dependency scan is chosen as the simplest scanner to start with (no external scanner binary; Gradle project is already present).

### Feature IDs

| ID | Feature | Implementation |
|----|---------|----------------|
| F3.3 | Dependency scan tool | `DependencyTool` — scan deps, return raw findings |
| F3.4 | Evidence normalization schema | `Finding` data class with required fields |
| F3.5 | Identifier agent | Run scans, normalize, map to OWASP via `OwasPackLoader` |

### Success Criteria

- [x] `Finding` model has all required fields (findingId, owaspCategory, summary, evidence, affectedAssets, confidence)
- [x] DependencyTool produces raw findings (fixture-based for MVP)
- [x] Identifier agent runs DependencyTool, normalizes output, assigns owaspCategory via `mapFindingToCategory`
- [x] Findings flow through the Identify stage and are usable by downstream Prioritizer
- [x] Unit tests for DependencyTool normalization and OWASP mapping

---

## 2. Prerequisites

| Prerequisite | Status |
|--------------|--------|
| Step 1 | ✓ Agent host, RepoTool |
| Step 2 | ✓ OWASP pack, `OwasPackLoader.mapFindingToCategory()` |
| Gradle project | ✓ `build.gradle.kts` present |
| signal-mappings | ✓ `dependency` scan type with A03/A08 patterns |

---

## 3. Implementation Order

1. **F3.4** — Define `Finding` schema (foundation for all downstream stages)
2. **F3.3** — Implement DependencyTool (raw scan output → list of raw findings)
3. **F3.5** — Implement Identifier agent (orchestrates scan → normalize → map)

---

## 4. Files Created / Modified

| Path | Purpose |
|------|---------|
| `src/main/kotlin/ai/vipt/models/Finding.kt` | Data class: findingId, owaspCategory, summary, evidence, affectedAssets, confidence |
| `src/main/kotlin/ai/vipt/tools/DependencyTool.kt` | Koog tool + DependencyScanner (fixture-based) |
| `src/main/kotlin/ai/vipt/agents/IdentifierService.kt` | Pure service: scan → normalize → map |
| `src/main/kotlin/ai/vipt/agents/IdentifierAgent.kt` | Delegates to IdentifierService |
| `src/main/kotlin/ai/vipt/tools/IdentifierTool.kt` | Koog tool exposing runIdentify |
| `src/main/kotlin/ai/vipt/Main.kt` | Wires DependencyTool + IdentifierTool |
| `src/test/.../FindingTest.kt` | Finding model tests |
| `src/test/.../DependencyToolTest.kt` | Dependency scan tests |
| `src/test/.../IdentifierServiceTest.kt` | Identifier flow tests |

---

## 5. Data Flow

```
DependencyTool.scan()
       │
       ▼
  Raw findings (package, CVE, severity, etc.)
       │
       ▼
  IdentifierAgent.identify()
       │
       ├─► OwasPackLoader.mapFindingToCategory("dependency", findingType, rawText)
       │
       ▼
  List<Finding> (normalized, with owaspCategory)
       │
       ▼
  Prioritizer (Step 5) / Treatment (Step 6)
```

---

## 6. Definition of Done

- [x] `Finding` data class implemented with required fields
- [x] DependencyTool produces scan results (fixture-based MVP)
- [x] IdentifierService invokes DependencyScanner and normalizes to `Finding`
- [x] `owaspCategory` assigned via `mapFindingToCategory` for each finding
- [x] Unit tests pass (FindingTest, DependencyToolTest, IdentifierServiceTest)
- [x] Agent can run "identify" via IdentifierTool and return structured findings

---

## 7. Next Step (Step 4)

F3.1, F3.2, F3.6 — SAST + DAST + parallel scan execution (Phase 3 completion).

---

## 8. Related Notes

| Document | Purpose |
|----------|---------|
| [F3.3 Dependency Scan Tool](features/F3.3-Dependency-Scan-Tool.md) | Design and options for DependencyTool |
| [F3.4 Evidence Normalization Schema](features/F3.4-Evidence-Normalization-Schema.md) | Finding schema and field definitions |
| [F3.5 Identifier Agent](features/F3.5-Identifier-Agent.md) | Identifier agent design and integration |
| [Testing Note](notes/Testing-Note.md) | Post-implementation test checklist and pass criteria |
