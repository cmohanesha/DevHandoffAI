# Feature Specification: DevHandoff AI
## Problem
Developer handovers omit pending work, tests and deployment details. Capture handovers and use one real hosted AI call to suggest actionable checklist items.
## User stories / acceptance criteria
- US1: Create, list, view, edit, delete handovers. Required project, title, description. Invalid input returns 400; missing ID returns 404.
- US2: Generate checklist for saved handover using Groq hosted model. Return and persist 3-7 actionable items. No key returns 503; quota returns 429; malformed response returns 502. Never pretend fallback text is AI-generated.
- US3: Mark checklist items done/undone and show status on screen.
- US4: Show handover list and checklist items in React, with loading/error handling.
## Nonfunctional
- JDK 17, Spring Boot, H2, React. Server-only API key. No sensitive input in logs. JaCoCo minimum 85% line coverage on application logic, verified by build.
- MVP is single-user local demo without login. External model is not required for CRUD.
## Known gaps (to close in I05)
- GroqClient has no unit tests; all HTTP status and exception paths uncovered.
- Frontend App.jsx component has no Vitest tests; only api.js is tested.
