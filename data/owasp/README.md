# OWASP Top 10:2025 Knowledge Pack

This directory contains the OWASP 2025 category definitions and signal mappings used by the Agentic VIPT Identifier and other agents.

## Files

| File | Purpose |
|------|---------|
| `categories.yaml` | A01–A10 category definitions (id, name, description, typical signals) |
| `signal-mappings.yaml` | Maps scan types (SAST, DAST, dependency) and log patterns to OWASP categories |

## Usage

- **Identifier agent** — Uses mappings to assign `owaspCategory` to normalized findings
- **Curator agent (F2.3)** — Can refresh from owasp.org/Top10 when OWASP updates
- **Prioritizer agent** — References categories for SLA assignment by risk type

## Source

- [OWASP Top 10:2025](https://owasp.org/Top10/2025/)
- Mappings derived from Agentic VIPT.md Stage I and industry conventions
