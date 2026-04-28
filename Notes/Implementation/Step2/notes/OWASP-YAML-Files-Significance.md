# Significance of OWASP YAML Files

**Relevant features:** F2.1, F2.2  
**Files:** `data/owasp/categories.yaml`, `data/owasp/signal-mappings.yaml`  
**Context:** [Step 2 Implementation Plan](../Impl-Plan.md)

---

## 1. Overview

The OWASP YAML files form the **security taxonomy backbone** of the Agentic VIPT pipeline. They are required for the Identifier agent (Step 3) to map scan findings and log patterns to OWASP Top 10:2025 categories (A01–A10).

---

## 2. Relation to Step 2

| Feature | File | Purpose |
|---------|------|---------|
| **F2.1** | `categories.yaml` | Canonical list of OWASP A01–A10 with id, name, description, typicalSignals |
| **F2.2** | `signal-mappings.yaml` | Maps scan types (SAST, DAST, dependency, etc.) and log patterns to OWASP categories |

Together they implement the OWASP knowledge pack and satisfy Step 2 success criteria.

---

## 3. What Each File Provides

### `categories.yaml` — Canonical taxonomy

Defines the OWASP Top 10:2025 categories:

- **id** — e.g. A01, A05
- **name** — e.g. Broken Access Control, Injection
- **description** — Full definition
- **typicalSignals** — Expected signal names (e.g. `idor`, `sql_injection`) for classification and reporting

This is the **single source of truth** for category metadata.

### `signal-mappings.yaml` — Classification rules

Two main sections:

| Section | Purpose |
|---------|---------|
| **scanTypeMappings** | Per scan type (SAST, DAST, dependency, SBOM, config): `primaryCategories` + `findingTypePatterns` (regex → category) |
| **logPatternMappings** | Patterns for SIEM/traces (e.g. `authentication.failed`, `access.denied`) → category |

These rules drive the classification logic:

1. **Pattern match** — If finding text matches a regex in `findingTypePatterns` or `logPatternMappings`, return that category
2. **Fallback** — Return first `primaryCategory` for the scan type

---

## 4. How They Are Used in the Project

```
OwasPackLoader.load()
       │
       ├── loadCategories()  ───────► categories.yaml → List<OwasCategory>
       │
       └── loadSignalMappings() ───► signal-mappings.yaml → SignalMappings
                    │
                    ▼
            OwasPack (in-memory)
                    │
       ┌────────────┼────────────┐
       ▼            ▼            ▼
  OwasTool    mapFindingToCategory()   Identifier agent (planned)
  (list/get)  (Step 3)                (assign owaspCategory)
```

- **OwasPackLoader** loads both YAMLs and builds the in-memory `OwasPack`
- **OwasTool** exposes `listCategories`, `getCategory`, `mapFindingToCategory` to agents
- **mapFindingToCategory** (in `OwasPackLoader.kt`) applies the three-step logic above

---

## 5. Downstream Consumers

| Component | Use |
|-----------|-----|
| **Identifier agent (Step 3)** | Assigns `owaspCategory` to each normalized finding |
| **Prioritizer agent** | Uses categories for SLA assignment and risk scoring |
| **Treatment agent** | Remediation playbooks organized by OWASP category |
| **Reporter agent** | OWASP posture reports by category |
| **Curator agent (F2.3)** | May refresh from owasp.org; loader has `invalidateCache()` |

---

## 6. Summary

`categories.yaml` and `signal-mappings.yaml` are the data layer of the OWASP pack. They standardize findings from SAST, DAST, dependency, SBOM, config scans, and logs into OWASP A01–A10. Without them, the Identifier agent cannot assign categories, and downstream prioritization, remediation, and reporting would lack a consistent taxonomy.
