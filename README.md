# DevHandoff AI
Spring Boot 3 / Java 17 / H2 + React/Vite. CRUD handovers and checklist tracking; optional real Groq free-tier model call. **No API key is needed for CRUD**, but AI generation requires a Groq API key and available free quota. No fabricated AI output is returned on failure.

## Start backend
Requires JDK 17 and Maven 3.9+. In `backend`: `mvn spring-boot:run` (Windows: `mvn.cmd spring-boot:run`). Runs at http://localhost:8080. H2 file DB under `./data`.

## Start frontend
Requires Node 20+. In `frontend`: `npm install` then `npm run dev` (Windows PowerShell with restricted scripts: `npm.cmd install`, `npm.cmd run dev`). Open Vite URL. `/api` proxies to localhost:8080.

## Enable AI
Create a Groq free-tier API key from https://console.groq.com/keys and set environment variable `GROQ_API_KEY` in the backend terminal before starting. Optional `GROQ_MODEL` defaults to `openai/gpt-oss-20b`. The AI endpoint calls `https://api.groq.com/openai/v1/chat/completions` from the **backend**. If the key is missing, endpoint returns 503; rate limit returns 429. Never put keys in frontend or commit them. Free-tier model availability and quotas can change; check your account. Only use approved, nonconfidential test data.

## Tests and coverage
`cd backend && mvn clean verify` runs JUnit tests and JaCoCo check with **minimum 0.85 line coverage for project classes** (excludes application bootstrap, DTOs, entities, repositories and config). The build fails if threshold is missed. `cd frontend && npm test` runs Vitest; `npm run build` builds UI. **Coverage has not been executed in the provided environment because Maven/dependencies are unavailable**. Do not report >85% achieved until `mvn clean verify` succeeds and inspect `backend/target/site/jacoco/index.html`.

## API
`GET/POST /api/handovers`, `GET/PUT/DELETE /api/handovers/{id}`, `POST /api/handovers/{id}/generate-checklist`, `PATCH /api/checklist-items/{id}`. API responses are JSON. Local demo has no authentication; do not deploy publicly without security.

## SDD workflow
Review `specs/001-devhandoff-ai/{spec,plan,tasks}.md`, update spec before implementation, then tests, and record each regeneration in `SPEC_CHANGELOG.md`. These are genuine authored SDD artifacts, not claims of running Spec-Kit generation commands.
