# Step 4 Implementation Plan: SAST + DAST + Parallel Scans

**Scope:** F3.1, F3.2, F3.6  
**Source:** [Feature-Analysis.md](../../Feature-Analysis.md) Section 5

---

## 1. Overview

### Goal

Complete Phase 3 (Evidence Collection + Identification) by adding SAST and DAST scanners and enabling parallel execution of all three scan types (SAST, DAST, dependency).

### Feature IDs

| ID | Feature | Implementation |
|----|---------|----------------|
| F3.1 | SAST tool adapter | Integrate SAST scanner, normalize output |
| F3.2 | DAST tool adapter | Integrate DAST scanner, normalize output |
| F3.6 | Parallel scan execution | SAST, DAST, dependency in parallel |

### Success Criteria

- [ ] SAST tool produces findings from source code scan
- [ ] DAST tool produces findings from live app scan (URL target)
- [ ] Identifier runs SAST, DAST, dependency in parallel; merges findings
- [ ] All findings normalized to `Finding` with `owaspCategory`

---

## 2. Prerequisites

| Prerequisite | Status |
|--------------|--------|
| Step 3 | ✓ Dependency scan, IdentifierService, Finding schema |
| signal-mappings | ✓ SAST, DAST scan types defined |
| OwasPackLoader | ✓ mapFindingToCategory for SAST, DAST |

---

## 3. Implementation Order

1. **F3.1** — SAST tool adapter (integrate scanner, normalize to Finding)
2. **F3.2** — DAST tool adapter (integrate scanner, normalize to Finding)
3. **F3.6** — Parallel execution in IdentifierService (run all scans, merge results)

---

## 4. Notes

- SAST target: project/repo directory (source code)
- DAST target: URL/IP of deployed application
- Parallel: use Kotlin coroutines or `runBlocking` with async; aggregate `List<Finding>`

---

## 5. Next Step (Step 5)

F1.4, F1.5 — Wire VIPT orchestration (strategy graph, V → I → P → T flow).
