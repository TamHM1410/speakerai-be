# Learning platform MVP - Sprint 1

Architecture source: `src/docs/learning-platform-architecture.md`.

## Scope

Sprint 1 implements only domains, categories, courses, modules, lessons, activities, enrollments and per-activity progress. Supported activity types are `THEORY`, `MULTIPLE_CHOICE` and `SPEAKING`.

Roadmaps, aggregate progress, streaks, recommendations, coding activities, Redis, RabbitMQ and microservices are not part of the runtime implementation.

## Persistence

All learning identifiers are UUID. `course_enrollments.user_id` and `user_activity_progress.user_id` reference the existing UUID `users.id`; authentication tables are unchanged. Enums use `EnumType.STRING`. JSONB is persisted as JSON text and parsed/validated with Google Gson.

V9/V10 were already applied before Sprint 1 alignment. V11 disables unsupported active activities, enforces the three active types, and adds the English speaking sample. V12 safely archives the legacy Spring Boot sample without deleting it, so the published Sprint 1 catalog contains one English course. Legacy out-of-scope tables remain untouched but unused.

## Modules

Each business module owns its entity and Spring Data repository. `CourseQueryService` composes the read model. Controllers return DTO records, never JPA entities. `ActivityContentValidator` validates stored JSON and removes correct-answer fields before lesson-reading responses.

## Verification

```powershell
.\mvnw.cmd test
.\mvnw.cmd clean verify
```

Repository integration tests run transactionally against PostgreSQL and roll back. Service and controller integration tests cover content filtering and all three versioned routes.
