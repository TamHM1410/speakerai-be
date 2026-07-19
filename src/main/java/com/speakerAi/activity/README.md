# Activity module

Owns lesson activities, public content filtering and submissions.

- Entity: `LessonActivity`
- Repositories: `LessonActivityRepository`, `UserActivityProgressRepository`
- Test: `ActivityContentValidatorTest`

## Current changes

- Added JSONB activity content mapping.
- Added Gson validation for THEORY, MULTIPLE_CHOICE and SPEAKING only.
- Private answers, solutions and hidden test cases are removed from catalog responses.
- Sprint 1 has no standalone activity submission endpoint.
