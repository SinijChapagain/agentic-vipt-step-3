# Step 3 Testing Note

**Use after implementation** — Follow this note to verify F3.3, F3.4, and F3.5.

---

## 1. Pre-Test Checklist

- [ ] Step 1 and Step 2 verified (agent runs, OwasTool works)
- [ ] `./gradlew build` completes without errors
- [ ] `data/owasp/categories.yaml` and `signal-mappings.yaml` present
- [ ] Project runs from project root (or `user.dir` resolves correctly)

---

## 2. F3.4 — Finding Model

### Unit Tests

- [ ] **Finding creation** — Instantiate `Finding` with all required fields; no validation errors
- [ ] **Optional fields** — `affectedAssets`, `confidence`, `scanType`, `severity`, `source` accept null/empty
- [ ] **Serialization** — If `toString()` or `toJson()` exists, output is parseable and contains all fields

### Manual Check

```kotlin
val f = Finding(
    findingId = "test-1",
    owaspCategory = "A03",
    summary = "Vulnerable dependency",
    evidence = "CVE-2024-1234",
    affectedAssets = listOf("org.example:lib:1.0")
)
// Assert f.owaspCategory == "A03", etc.
```

---

## 3. F3.3 — Dependency Scan Tool

### Unit Tests

- [ ] **scanDependencies()** — Returns non-empty string (JSON or structured text)
- [ ] **Output format** — Raw findings contain: package/artifact, version, CVE/vulnerabilityId or description
- [ ] **OWASP mapping input** — Text includes tokens that map to A03 (e.g. "CVE", "vulnerability") or A08 (e.g. "typosquatting")
- [ ] **Error handling** — Non-Gradle or invalid path returns clear error message (not crash)
- [ ] **Determinism** — Same input produces same output (for fixture-based impl)

### Manual Check

- Run `DependencyTool.scanDependencies()` (or equivalent) from test or REPL
- Verify at least one finding has content suitable for `mapFindingToCategory("dependency", ...)` to return A03 or A08

---

## 4. F3.5 — Identifier Agent / Service

### Unit Tests

- [ ] **identify() returns List<Finding>** — Not empty when DependencyTool returns findings
- [ ] **Each Finding has owaspCategory** — All findings have A01–A10 category
- [ ] **OWASP mapping** — CVE/vulnerability findings map to A03; typosquatting/unsigned map to A08
- [ ] **fallback** — Unknown finding type gets primary category (A03 for dependency)
- [ ] **findingId unique** — No duplicate IDs in result
- [ ] **summary and evidence populated** — Non-blank for each finding

### Manual Check

```kotlin
val findings = IdentifierService.identify(Paths.get("."))
// Assert findings.isNotEmpty()
// Assert findings.all { it.owaspCategory.matches(Regex("A0[1-9]|A10")) }
```

---

## 5. Integration — Identifier via Agent

If `IdentifierTool` is wired into the main agent:

- [ ] Agent responds to: "Run identify" / "Scan dependencies" / "Run dependency scan"
- [ ] Tool output shows findings with OWASP category
- [ ] Each finding line includes: category (e.g. A03), summary, evidence or affected asset

### Manual Check

```
You: Run dependency scan
Agent: [Should invoke IdentifierTool / DependencyTool and list findings with OWASP categories]
```

---

## 6. OWASP Mapping Verification

| Raw text / finding type | Expected category |
|-------------------------|-------------------|
| CVE-2024-1234, vulnerability | A03 |
| outdated dependency | A03 |
| deprecated package | A03 |
| typosquatting | A08 |
| malicious package | A08 |
| unsigned artifact | A08 |
| Unknown / generic | A03 (fallback) |

Run `OwasPackLoader.load()?.mapFindingToCategory("dependency", <text>, null)` for each; assert expected result.

---

## 7. Test Commands Summary

```bash
# Run all unit tests
./gradlew test

# Run specific test classes (adjust names to actual)
./gradlew test --tests "ai.vipt.models.FindingTest"
./gradlew test --tests "ai.vipt.tools.DependencyToolTest"
./gradlew test --tests "ai.vipt.agents.IdentifierAgentTest"

# Run agent (manual integration test)
./gradlew run --args="Run dependency scan"
```

---

## 8. Pass Criteria

Step 3 is **test-complete** when:

- [ ] All unit tests pass
- [ ] Finding model meets schema (F3.4)
- [ ] DependencyTool produces mappable output (F3.3)
- [ ] Identifier returns `List<Finding>` with valid `owaspCategory` (F3.5)
- [ ] Agent can run identify and present findings (if IdentifierTool wired)
