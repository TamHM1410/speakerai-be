# Activity module

Owns lesson activities, public content filtering and submissions.

- Entity: `LessonActivity`
- Repositories: `LessonActivityRepository`, `UserActivityProgressRepository`
- Public DTOs: typed theory, multiple-choice, and speaking content
- Tests: content validation, public safety, course/lesson response shape

Internal JSONB is parsed into type-specific internal models and mapped through an explicit public allowlist:

- `THEORY` exposes `body`;
- `MULTIPLE_CHOICE` exposes `question` and ordered `{id,text}` options;
- `SPEAKING` exposes `referenceText` and nullable `audioUrl`.

Correct answers, option correctness, evaluation criteria, evaluator configuration, solutions, internal prompts, and model instructions are never copied to public DTOs. The OpenAPI generation test verifies that internal models/fields are absent from `/v3/api-docs`.

Existing submission endpoints and evaluation behavior are unchanged and are not part of this read-foundation completion claim.
