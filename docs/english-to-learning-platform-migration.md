# English application to learning platform migration

## Current phase

This phase establishes the generic read contract needed by the first frontend learning migration. It does not replace the application, delete legacy English tables, or change authentication/user behavior.

The generic read hierarchy is authoritative for new frontend course and lesson screens:

```text
LearningDomain
→ Category
→ Course
→ CourseModule
→ Lesson
→ LessonActivity
```

Enrollment, activity submission, learner progress, roadmaps, achievements, recommendations, leaderboards, social learning, advanced analytics, and admin CMS behavior are not completed or verified by this phase. Some older code/tables for those capabilities already coexist in the repository; they are not part of this contract-foundation verification.

## Legacy English structure

The retained legacy implementation includes:

- `theory_topics` and `theory_contents`, exposed under `/api/theory`;
- `practice_records`, with the currently empty `/api/practice` controller surface;
- Whisper/Ollama speech evaluation under `/api/speech`;
- translation under `/api/translate`;
- legacy answer-bearing theory `extra_data` seeded in V8.

Those APIs and tables are unchanged. The legacy theory response is not the authoritative safe lesson-reading contract because its `extraData` may contain answers.

## Generic structure and mapping

| Legacy or previous seed | Generic authoritative representation in this phase |
| --- | --- |
| English as an application-wide assumption | `LearningDomain(code=LANGUAGE)` |
| V10 `Category(code=ENGLISH_COMMUNICATION)` | `Category(code=ENGLISH)` |
| V10 `Course(code=ENGLISH_A1)` | `Course(code=ENGLISH_COMMUNICATION_A1)` |
| V10 `CourseModule(code=GREETINGS)` | `CourseModule(code=INTRODUCTIONS)` |
| V10 `Lesson(code=INTRODUCE_YOURSELF)` | `Lesson(code=GREETING_PEOPLE)` |
| `TheoryTopic` / `TheoryContent` | Future source material for `THEORY` activities; representative greeting content is present now |
| Legacy practice question data | `MULTIPLE_CHOICE` activity with internal answer data and an answer-free public DTO |
| Speech prompt and evaluation integration | `SPEAKING` activity; evaluator configuration remains internal |
| `PracticeRecord` | Candidate source for later submission/progress migration; not migrated in this phase |

The stable V10/V11 UUIDs are preserved so existing UUID-based links continue to work. V14 changes the seeded business codes listed above; frontend logic that compares the old code strings must migrate.

## Database state

The actual schema defined by Flyway uses `users.id UUID`. Generic learning tables were added by V9:

- `learning_domains`;
- `categories`;
- `courses`;
- `course_modules`;
- `lessons`;
- `lesson_activities`.

Other enrollment, roadmap, and progress tables also exist from earlier migrations but are outside this phase.

`V14__align_initial_english_learning_contract.sql` is data-only. It:

- keeps all existing UUIDs;
- aligns the initial hierarchy to `LANGUAGE → ENGLISH → ENGLISH_COMMUNICATION_A1 → INTRODUCTIONS → GREETING_PEOPLE`;
- preserves the three supported activity types and their order;
- changes multiple-choice options to typed `{id,text}` objects;
- retains the original internal `correctAnswer=Hello` compatibility for the existing evaluator while also storing `correctOptionId=A`;
- does not modify `users`, `user_auth`, `auth_sessions`, `hash_password`, or legacy English tables;
- guards business-code updates against duplicate-code constraint failures.

No service was started for this change. A read-only audit of the already-running configured PostgreSQL database confirmed Flyway V13, UUID identifiers, `TIMESTAMPTZ` learning audit columns, and zero checked duplicate-code/order, required-key-null, and hierarchy-orphan risks before V14. V14 was also executed inside a transaction against that V13 schema and rolled back after checking the target hierarchy/content, so the existing database remained at V13. Separately, an empty temporary database successfully applied the complete V1–V14 Flyway chain and produced the exact target hierarchy/activity order; that temporary database was then removed.

## APIs added and retained

Added:

```http
GET /api/v1/domains
GET /api/v1/categories?domainId={domainId}
GET /api/v1/lessons/{lessonId}
```

Retained and enriched additively:

```http
GET /api/v1/courses
GET /api/v1/courses/{courseId}
GET /api/v1/courses/{courseId}/content
```

The existing security configuration is unchanged. Course GET routes remain anonymous/public. Domain, category, and lesson GET routes continue through the existing authenticated fallback and return HTTP 403 without authentication. OpenAPI marks those operations with `bearerAuth`.

The list endpoints remain unpaginated arrays to preserve the current frontend contract. Pagination is deferred until the catalog size or frontend contract warrants it.

## Public activity content

`LessonActivity.content` remains internal JSONB. Read APIs map it to one of three explicit public classes.

Theory:

```json
{
  "body": "Hello is a common greeting."
}
```

Multiple choice:

```json
{
  "question": "Which sentence is a greeting?",
  "options": [
    {"id": "A", "text": "Hello!"},
    {"id": "B", "text": "Goodbye!"}
  ]
}
```

Speaking:

```json
{
  "referenceText": "Hello! Nice to meet you.",
  "audioUrl": "/audio/introduce-yourself.mp3"
}
```

Public mapping is allowlist-based. It never copies correct answers, per-option correctness, evaluator configuration, evaluation criteria, internal prompts, solutions, or model-only instructions. The internal content classes do not appear in OpenAPI.

## Frontend contract impact

Existing paths, array/list shapes, stable UUIDs, `courseId`, `courseName`, and `modules → lessons → activities` nesting are preserved.

Additive fields include:

- course category, image, status, publication timestamp, and fuller metadata;
- course metadata on the content response;
- module description and estimated time;
- lesson description, estimated time, and `available`;
- typed activity content and option identifiers.

Potentially breaking value changes are limited to the four seeded business codes renamed by V14. The public multiple-choice option representation changes from legacy strings to `{id,text}` objects in the generic read contract. Frontends should submit/store option IDs rather than infer correctness.

## Rollback considerations

Flyway migrations are forward-only and existing applied migrations must not be edited. If V14 must be reversed after deployment, add a follow-up migration that restores the previous codes/content. The preserved UUIDs make that rollback deterministic. Legacy theory, practice, speech, and translation tables/APIs remain available throughout rollback.

Before applying V14 in a shared environment, query for target-code duplicates and inspect custom edits to the deterministic seed UUIDs. The migration guards unique-code changes, but an environment with conflicting custom catalog data may require an explicit reconciliation migration.

## Remaining phases

1. Apply V14 to each shared environment through its normal deployment/startup path and verify environment-specific custom catalog data afterward.
2. Migrate additional V8 theory/IPA content into lessons and typed activities.
3. Migrate frontend consumers from legacy theory reads and old code strings.
4. Define enrollment/access-based lesson availability; this phase reports active published-course lessons as available.
5. Implement and verify enrollment, submission, and progress only under separate explicit scope.
6. Retire legacy APIs/tables only after frontend migration, data verification, and compatibility monitoring.
