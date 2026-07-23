# Learning platform read-contract foundation

Architecture source: `src/docs/learning-platform-architecture.md`.

## Scope

This foundation implements the generic domain/category/course/module/lesson/activity read contract. Supported public activity types are `THEORY`, `MULTIPLE_CHOICE` and `SPEAKING`.

Enrollment, submissions, progress, roadmaps, aggregate progress, streaks, recommendations, coding activities, Redis, RabbitMQ and microservices are not part of this phase's completion claim, even where older code or tables coexist in the repository.

## Persistence

All learning identifiers are UUID. `course_enrollments.user_id` and `user_activity_progress.user_id` reference the existing UUID `users.id`; authentication tables are unchanged. Enums use `EnumType.STRING`. JSONB is persisted as JSON text and parsed/validated with Google Gson.

V9/V10 introduced and seeded the generic model. V11 disables unsupported active activities, enforces the three active types, and adds the English speaking sample. V12 archives the legacy Spring Boot sample. V14 preserves stable UUIDs while aligning the initial business codes/content with the frontend contract. Legacy out-of-scope tables remain untouched.

## Modules

Each business module owns its entity and Spring Data repository. `CourseQueryService` composes the read model with batched lesson/activity queries. Controllers return Java class DTOs, never JPA entities. Activity content is validated as an internal model and copied to typed public allowlist DTOs.

## Verification

```powershell
.\mvnw.cmd test
.\mvnw.cmd clean verify
```

Repository integration tests run transactionally against PostgreSQL and roll back when that service is available. Service/controller/OpenAPI tests cover ordering, safe public content, all six versioned read routes, common errors, and existing authorization boundaries.
