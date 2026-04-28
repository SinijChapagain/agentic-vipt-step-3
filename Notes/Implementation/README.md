# Implementation Notes — Structure

This directory holds step-wise implementation notes for the Agentic VIPT project. Each **Step** corresponds to a development milestone (typically one or more features from [Feature-Analysis.md](../Feature-Analysis.md)).

## Step Status

| Step | Scope | Status |
|------|-------|--------|
| 1 | F1.2, F1.3 — Hello agent + RepoTool | ✓ Done, verified |
| 2 | F2.1, F2.2, F2.4 — OWASP pack | ✓ Done, verified |
| 3 | F3.3, F3.4, F3.5 — Dependency scan + Identifier | ✓ Done |
| 4 | F3.1, F3.2, F3.6 — SAST + DAST + parallel scans | Planned |
| 5 | F1.4, F1.5 — VIPT orchestration | Planned |
| 6 | F4.1–F4.5 — Prioritization | Planned |
| 7 | F5.1, F5.5 — Playbooks + Treatment | Planned |
| 8 | F5.6, F6.5 — Verifier + Reporter | Planned |

---

## Folder Structure

```
Notes/Implementation/
├── README.md                 # This file
├── Step1/
│   ├── Impl-Plan.md          # Main implementation plan for the step
│   ├── features/             # Notes per feature (F1.2, F1.3, etc.)
│   └── notes/                # General step-level notes
├── Step2/
│   ├── Impl-Plan.md
│   ├── features/             # F2.1, F2.2, F2.4 notes
│   └── notes/                # OWASP pack, cross-cutting notes
├── Step3/
│   ├── Impl-Plan.md
│   ├── features/             # F3.3, F3.4, F3.5 notes
│   └── notes/
├── Step4/
│   ├── Impl-Plan.md
│   ├── features/             # F3.1, F3.2, F3.6 notes
│   └── notes/
└── StepN/
    ├── Impl-Plan.md
    ├── features/
    └── notes/
```

## Conventions

| Folder   | Purpose |
|----------|---------|
| **StepN/** | One folder per implementation step. Contains the main plan and subfolders. |
| **Impl-Plan.md** | Primary implementation plan for that step (scope, design, success criteria). |
| **features/** | Multiple notes per **Feature** (e.g. F2.1, F2.2). Use `F<id>-<short-topic>.md` (e.g. `F2.1-OWASP-Categories.md`). |
| **notes/** | Multiple notes at the **Step** level (architecture, significance docs, cross-cutting topics). |

## Naming

- **Feature notes:** `F<FeatureId>-<topic>.md` — e.g. `F2.2-Signal-Mappings.md`
- **Step notes:** `<topic>.md` — e.g. `OWASP-YAML-Files-Significance.md`

## Migration

The previous `Notes/Implmentation/` folder (with typo) has been superseded by this structure. Step plans have been moved here.
