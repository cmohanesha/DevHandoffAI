# Technical Plan
React/Vite -> Vite /api proxy -> Spring Boot REST -> JPA/H2. Handover 1-to-many ChecklistItem. HandoverService implements CRUD and validates existence; AiChecklistService invokes Groq with Java HttpClient, parses JSON, persists checklist items. Provider adapter is injectable for isolated unit tests. Frontend uses fetch. Return explicit 429/502/503 errors, not silent mock success. Tests: Mockito unit tests and MockMvc controller tests. Coverage gate: JaCoCo 0.85 line minimum for business/service/controller package.
## Additional test requirements for I05
- GroqClientTest: cover missing API key (503), 429 (rate limit), non-2xx (502), valid JSON response (3-7 items), invalid checklist JSON, malformed item entries, exception wrapping (502).
- App.jsx Vitest tests: cover render, add/edit/delete handover, generate-checklist toggle, error handling.
