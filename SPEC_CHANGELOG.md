# DevHandoff AI: SPEC_CHANGELOG
**Status:** Source-generation log, not a claim that Spec-Kit CLI or tests ran. Each iteration lists generated artifacts and evidence status.

| Iteration | Specification change | Regeneration produced | Verification |
|---|---|---|---|
| I01 - baseline | CRUD handovers with required fields and H2 persistence | `spec.md`, `plan.md`, `tasks.md`, entities, repository, service, controller | Files authored; not runtime-tested |
| I02 - AI integration | Add one actual Groq hosted-model call, persist checklist, explicit 429/502/503 errors | `GroqClient`, `AiChecklistService`, endpoint, UI action | Files authored; live call not tested |
| I03 - quality | Add unit/integration tests, JaCoCo 85% line gate and frontend test | JUnit tests, `pom.xml` coverage rule, Vitest test | Tests authored; Maven unavailable here; coverage unverified |
| I04 - delivery | Add SDD traceability, startup and demo instructions | README, changelog, task verification checklist | Documentation reviewed |
| I05 - delivery | Frontend Test Coverage | Documentation reviewed |

## Next regeneration entry template
- Iteration ID/date:
- Requirement/acceptance criteria changed:
- Spec/plan/tasks diff:
- Source files regenerated:
- Tests added/updated:
- Actual commands/results and JaCoCo line coverage:
- Commit hash / evidence:
- Status: implemented / verified / blocked

## Iteration I05: Frontend Test Coverage

### Changes
- Configured Vitest V8 coverage.
- Added frontend coverage thresholds.
- Added UI interaction and error-handling tests.

### Acceptance Criteria
- [ ] Frontend line coverage >85%
- [ ] Frontend branch coverage >=86%
- [ ] Frontend function coverage >=86%
- [ ] Frontend tests pass
- [ ] Production build succeeds

### Verification
Actual coverage: Pending
Test result: Pending
