# Step 2 Implementation Plan: OWASP 2025 Knowledge Pack

**Scope:** F2.1, F2.2, F2.4  
**Source:** [Feature-Analysis.md](../../Feature-Analysis.md) Section 5

---

## 1. Overview

### Goal

Create the OWASP Top 10:2025 knowledge pack: embedded category definitions and signal mappings. This pack is required for the Identifier agent (Step 3) to map scan findings to OWASP categories.

### Feature IDs

| ID | Feature | Implementation |
|----|---------|----------------|
| F2.1 | OWASP A01–A10 category list | `data/owasp/categories.yaml` |
| F2.2 | Signal mappings | `data/owasp/signal-mappings.yaml` |
| F2.4 | OWASP pack storage | `data/owasp/` with README |

### Success Criteria

- [x] `data/owasp/categories.yaml` defines all A01–A10
- [x] `data/owasp/signal-mappings.yaml` maps SAST, DAST, dependency, config to categories
- [x] Loader (`OwasPackLoader`) can load pack and map findings
- [x] Unit tests pass
- [x] Agent can query OWASP pack via `OwasTool`

---

## 2. Files Created

| Path | Purpose |
|------|---------|
| `data/owasp/categories.yaml` | A01–A10 with id, name, description, typicalSignals |
| `data/owasp/signal-mappings.yaml` | scanTypeMappings, logPatternMappings |
| `data/owasp/README.md` | Pack documentation |
| `src/main/kotlin/ai/vipt/owasp/OwasCategory.kt` | Data class |
| `src/main/kotlin/ai/vipt/owasp/OwasPackLoader.kt` | Loader + `mapFindingToCategory` |
| `src/main/kotlin/ai/vipt/tools/OwasTool.kt` | Koog tool for agent to query pack |

---

## 3. Signal Mapping Logic

1. **Pattern match** — If finding text matches a regex in `findingTypePatterns`, return that category
2. **Log patterns** — If text matches `logPatternMappings`, return that category
3. **Fallback** — Return first `primaryCategory` for the scan type

---

## 4. Definition of Done

- [x] `data/owasp/categories.yaml` defines all A01–A10
- [x] `data/owasp/signal-mappings.yaml` maps SAST, DAST, dependency, SBOM, config
- [x] OwasPackLoader loads pack; `mapFindingToCategory` implements 3-step logic
- [x] OwasTool integrated; agent can list categories, get category details, map findings
- [x] OwasPackLoaderTest passes
- [x] **Verified** — Step 2 commit tested (2026-02-25)

---

## 5. Next Step (Step 3)

F3.3, F3.4, F3.5 — Dependency scan + Identifier agent. Uses `OwasPackLoader.mapFindingToCategory()` to assign `owaspCategory` to findings.

---

## 6. Related Notes

- [OWASP YAML Files Significance](notes/OWASP-YAML-Files-Significance.md) — Role of `categories.yaml` and `signal-mappings.yaml` in the project
