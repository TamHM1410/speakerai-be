# Project Instructions

## 1. Project Overview

This project uses a **business-oriented modular monolith** architecture.

The application is organized by business capability instead of technical layer. Each business module should contain its
own entity, repository, service, DTO, mapper, controller, validation, documentation, and tests when applicable.

Main business modules:

* `user`
* `authentication`
* `domain`
* `category`
* `course`
* `lesson`
* `activity`
* `enrollment`
* `progress`
* `roadmap`

Do not convert the project into microservices unless explicitly requested.

The project is evolving from an English-speaking application into a generic learning platform.

English must be represented as learning content inside the platform rather than being hard-coded into the architecture.

Target hierarchy:

```text
Domain
→ Category
→ Course
→ CourseModule
→ Lesson
→ Activity
```

Initial supported activity types:

* `THEORY`
* `MULTIPLE_CHOICE`
* `SPEAKING`

The architecture must remain extensible for future activity types such as:

* `TRUE_FALSE`
* `MULTIPLE_SELECT`
* `FILL_IN_THE_BLANK`
* `MATCHING`
* `ORDERING`
* `LISTENING`
* `WRITING`
* `CODING`
* `DEBUGGING`

Do not implement future activity types unless explicitly requested.

---

## 2. Instruction Priority

Before making changes, follow instructions in this order:

1. The current user task.
2. The nearest module-level `AGENTS.md`.
3. This project-level `AGENTS.md`.
4. Existing project conventions and patterns.
5. General Spring Boot and Java best practices.

When instructions conflict, the instruction closest to the affected module has higher priority unless it violates an
explicit task constraint.

Do not ignore an explicit user requirement because an existing convention is different.

---

## 3. Existing Authentication and User Schema

The authentication and user modules already exist and are considered stable.

Do not modify the following unless the task explicitly requires it:

* `users`
* `user_auth`
* `auth_sessions`
* `hash_password`
* JWT authentication flow
* access-token generation
* refresh-token flow
* session revocation behavior
* login behavior
* registration behavior
* password encoding behavior
* existing Spring Security configuration
* existing authentication endpoints

Do not rename:

* `hash_password`
* existing authentication tables
* existing authentication columns
* existing authentication classes

Do not perform style-only refactoring inside authentication or user modules.

Learning modules must reference a user through the existing `userId`.

Do not add learning-specific fields to the User entity.

Examples of fields that must not be added to User:

* `currentCourseId`
* `currentLessonId`
* `completedLessons`
* `learningProgress`
* `currentStreak`
* `totalLearningSeconds`
* `lastActivityId`
* `activeRoadmapId`

These fields belong to learning, enrollment, or progress modules.

Before adding a foreign key to the existing user table:

1. Inspect the actual table name.
2. Inspect the actual primary-key type.
3. Reuse the existing project convention.
4. Do not assume the user identifier is UUID without verification.

---

## 4. Technology Stack

Use the existing project versions and dependencies.

Main stack:

* Java 21
* Spring Boot
* Spring Data JPA
* Hibernate 6
* Spring Security
* PostgreSQL
* Flyway
* Lombok
* Maven
* Jackson
* Bean Validation

Do not add a new library when the existing stack already provides an appropriate solution.

Before adding a dependency:

1. Check whether an equivalent dependency already exists.
2. Check whether Spring Boot or Java provides the required feature.
3. Explain why the new dependency is necessary.
4. Prefer a dependency managed by the existing Spring Boot dependency management.
5. Do not introduce automatic mapping libraries for simple DTO mapping.

Do not upgrade Java, Spring Boot, Hibernate, PostgreSQL, Flyway, Maven plugins, or unrelated dependencies unless
explicitly requested.

---

## 5. Architecture Rules

### 5.0 Java model consistency

* Use Java classes for all new entities, DTOs, request models, and response models.
* Do not introduce Java `record` types in new code.
* Do not mix class-based and record-based models within a feature.
* Existing legacy records outside the current task do not need unrelated refactoring.
* Prefer Lombok `@Builder` when constructing DTOs and business models.
* Map DTOs manually, field by field, so mappings remain explicit and easy to test.
* Do not introduce automatic mapping libraries when manual mapping is sufficient.
* Avoid long positional constructors in application mapping code.
* Use enums instead of unvalidated strings for finite business states.
* Persist enums using `EnumType.STRING`.
* Do not persist enum ordinals.
* Avoid generic `Map<String, Object>` request and response contracts when a typed model is practical.

### 5.1 Business-oriented package structure

Organize code by business module.

Preferred structure:

```text
src/main/java/<base-package>/
├── authentication/
├── user/
├── domain/
├── category/
├── course/
├── lesson/
├── activity/
├── enrollment/
├── progress/
└── roadmap/
```

Each module should own its implementation.

Example:

```text
course/
├── Course.java
├── CourseRepository.java
├── CourseService.java
├── CourseController.java
├── CourseMapper.java
├── dto/
│   ├── CourseCreateRequest.java
│   ├── CourseUpdateRequest.java
│   ├── CourseResponse.java
│   └── CourseSummaryResponse.java
├── validation/
├── exception/
└── docs/
```

Do not organize all entities, repositories, services, or controllers into global technical-layer packages such as:

```text
entity/
repository/
service/
controller/
```

Shared abstractions may remain in common packages only when they are genuinely shared by multiple business modules.

Do not create a generic `util` package for business logic.

### 5.2 Module boundaries

A module may call another module through:

* a public service;
* a query service;
* a stable DTO;
* a repository only when existing project conventions explicitly allow it.

Prefer calling another module's service rather than directly accessing its repository.

Do not create circular dependencies between modules.

Examples:

* `activity` may depend on `lesson`.
* `progress` may depend on `activity`, `lesson`, `course`, and `enrollment`.
* `lesson` must not depend on `progress`.
* `authentication` must not depend on learning modules.

Keep dependency direction clear.

### 5.3 Controllers

Controllers must:

* handle HTTP concerns;
* validate input;
* call services;
* return DTOs;
* use appropriate HTTP status codes.

Controllers must not:

* contain business logic;
* directly access repositories;
* expose JPA entities;
* manually manage transactions;
* construct complex domain state;
* contain large mapping blocks when a mapper belongs in the module.

Use Bean Validation annotations on request DTOs.

Examples:

* `@NotNull`
* `@NotBlank`
* `@Size`
* `@Min`
* `@Max`
* `@Positive`

Use `@Valid` at controller boundaries.

### 5.4 Services

Services own business logic and transaction boundaries.

Use constructor injection.

Dependencies must normally be declared:

```java
private final SomeRepository someRepository;
```

Prefer:

```java

@RequiredArgsConstructor
@Service
public class CourseService {
}
```

Do not use field injection.

Do not use `@Autowired` on fields.

Public service methods that change persistent state should normally define an appropriate transaction boundary.

Do not annotate every method with `@Transactional` without understanding its purpose.

Use:

```java
@Transactional(readOnly = true)
```

for read-only service operations when appropriate.

Use:

```java
@Transactional
```

for state-changing workflows.

Do not introduce `REQUIRES_NEW` unless the task explicitly requires independent commit behavior and the consequences
have been reviewed.

### 5.5 Repositories

Repositories should contain persistence queries, not business logic.

Prefer derived query methods for simple queries.

Use JPQL or native SQL only when:

* a derived query is unsuitable;
* performance requires it;
* PostgreSQL-specific behavior is required;
* the query is easier to understand and maintain explicitly.

When adding a query:

* verify indexes;
* consider pagination;
* consider duplicate rows from joins;
* avoid unnecessary eager loading;
* check for N+1 query behavior.

Use `Optional<T>` for repository lookups where absence is valid.

Do not return `null` from new repository methods when `Optional` is appropriate.

### 5.6 DTOs and mapping

Never expose JPA entities directly from controllers.

Use separate DTOs for:

* create requests;
* update requests;
* summaries;
* detailed responses;
* submissions;
* evaluation results.

Do not reuse one DTO for unrelated API operations merely to reduce file count.

Map DTOs manually.

Example:

```java

@Component
public class CourseMapper {

    public CourseResponse toResponse(Course course) {
        return CourseResponse.builder()
                .id(course.getId())
                .code(course.getCode())
                .title(course.getTitle())
                .status(course.getStatus())
                .build();
    }
}
```

Do not place HTTP-specific response DTO construction inside entities.

Do not add computed API getters to entities solely for serialization.

### 5.7 Entities

Entities represent persistent state.

Use the existing project convention for:

* primary keys;
* auditing;
* timestamps;
* optimistic locking;
* equality;
* UUID generation.

Do not add Lombok `@Data` to new JPA entities by default.

Prefer explicit combinations such as:

```java
@Getter
@Setter
@NoArgsConstructor
```

Avoid generated `toString`, `equals`, and `hashCode` methods that traverse relationships.

Do not include bidirectional associations unless both directions are required.

Prefer unidirectional relationships where practical.

Avoid `FetchType.EAGER` unless the relationship is always required and the performance impact is understood.

Default to lazy loading for associations.

Do not serialize lazy relationships directly.

Use explicit foreign-key columns and meaningful constraint names in Flyway migrations.

### 5.8 JSONB activity content

Dynamic activity content may be stored as PostgreSQL `JSONB`.

Fields used for the following purposes should generally remain normal columns:

* filtering;
* sorting;
* joining;
* uniqueness;
* foreign keys;
* status;
* activity type;
* required flags;
* order index;
* score configuration.

Activity-specific content may be stored in JSONB.

Examples:

* theory markdown;
* quiz options;
* speaking reference text;
* evaluation criteria;
* audio metadata.

Backend code must validate JSONB content according to `activityType`.

Do not assume all activity types share the same content structure.

Do not expose hidden evaluation data before submission.

Examples of data that must not be included in lesson-reading responses:

* correct quiz answers;
* hidden test cases;
* grading prompts;
* internal evaluator configuration;
* model-only instructions.

Use separate internal and public activity content models when necessary.

### 5.9 Activity evaluation

Activity evaluation must remain extensible.

Do not place every activity type inside one large controller or service switch.

Prefer a strategy abstraction:

```java
public interface ActivityEvaluator {

    ActivityType supports();

    ActivityEvaluationResult evaluate(
            LessonActivity activity,
            ActivitySubmissionRequest request
    );
}
```

Each evaluator should own one activity type or one closely related family of activity types.

Initial evaluators may include:

* `TheoryActivityEvaluator`
* `MultipleChoiceActivityEvaluator`
* `SpeakingActivityEvaluator`

Use a registry or resolver to select the evaluator.

Unsupported activity types must fail with a clear business exception.

External services such as Whisper, Ollama, translation, or text-to-speech must remain behind dedicated integration
services.

Do not put HTTP client calls directly in controllers.

### 5.10 Progress ownership

Progress belongs to the progress module.

Do not store progress counters directly in:

* User;
* Course;
* Lesson;
* Activity.

Progress calculations must use a clearly documented definition.

Recommended definitions:

```text
Lesson progress
= completed required activities / total required activities

Module progress
= completed required lessons / total required lessons

Course progress
= completed required modules / total required modules

Roadmap progress
= completed required courses / total required courses
```

When a submission updates multiple progress levels, perform the logically related changes within one transaction unless
there is an explicit architectural reason not to.

Do not update progress using uncontrolled event chains in the initial modular-monolith implementation.

Progress update logic must be idempotent where duplicate submissions are possible.

### 5.11 Enrollment ownership

Enrollment belongs to the enrollment module.

Enrollment should determine:

* whether a user has joined a course;
* enrollment status;
* enrollment time;
* start time;
* completion time;
* optional current learning position when required.

Do not duplicate enrollment state inside User or Course.

Enforce uniqueness for the relevant user-course pair.

The service must safely handle repeated enroll requests.

### 5.12 Roadmaps

A roadmap groups courses.

A roadmap does not directly own modules, lessons, or activities.

Do not implement roadmap-specific progress by copying course-progress logic into controllers.

Roadmap progress belongs to the progress or roadmap module according to the existing module boundary chosen for the
feature.

Do not implement roadmap features until requested.

---

## 6. Database and Flyway Rules

All schema changes must use Flyway.

Never modify an existing migration that may already have been applied.

Create a new migration for every schema change.

Before creating a migration:

1. Inspect the latest migration version.
2. Inspect the actual database schema.
3. Check whether the target table or column already exists.
4. Check existing naming conventions.
5. Check existing data that may violate new constraints.
6. Check foreign-key type compatibility.

Use snake_case for:

* table names;
* column names;
* index names;
* constraint names.

Use meaningful constraint names.

Example:

```sql
CONSTRAINT uk_course_code UNIQUE (code)
```

Use PostgreSQL-native types where appropriate:

* `UUID`
* `TIMESTAMPTZ`
* `JSONB`
* `NUMERIC(5,2)`

Do not use floating-point types for persisted scores or percentages when exact decimal behavior is required.

Before adding `NOT NULL` to an existing column:

1. inspect existing null values;
2. backfill safely;
3. then add the constraint.

Before adding a unique constraint:

1. detect duplicates;
2. define a cleanup or migration strategy;
3. add the constraint only after data is valid.

Before adding a foreign key:

1. verify orphan rows;
2. verify matching column types;
3. verify delete behavior;
4. avoid unsafe cascade deletion.

Do not use `ON DELETE CASCADE` for learning history unless the business requirement explicitly permits deleting
dependent learning records.

Create indexes for:

* foreign-key columns used in queries;
* frequent filters;
* ordering fields when relevant;
* unique business identifiers;
* progress lookups by user and resource.

Do not add indexes without a realistic query use case.

Migration scripts must work on:

* a clean database;
* an existing development database containing previous migrations.

Do not include production secrets or environment-specific data in migrations.

---

## 7. API Design Rules

Use RESTful APIs consistent with existing project conventions.

Recommended base path:

```text
/api/v1
```

Do not change existing API versioning conventions if the project already uses another stable convention.

Use plural resource names where appropriate.

Examples:

```text
GET  /api/v1/courses
GET  /api/v1/courses/{courseId}
GET  /api/v1/courses/{courseId}/content
POST /api/v1/courses/{courseId}/enrollments
GET  /api/v1/users/me/enrollments
GET  /api/v1/lessons/{lessonId}
POST /api/v1/activities/{activityId}/submissions
```

Do not expose repository query shapes as public API contracts.

API responses should be stable and explicit.

Document:

* nullable fields;
* enum values;
* validation constraints;
* authentication requirements;
* error responses;
* date-time format;
* pagination behavior.

Use ISO-8601 date-time formats.

Do not return database-specific JSON structures directly when a typed response is more appropriate.

Breaking API changes must be clearly identified.

When possible, prefer additive changes over replacing existing fields.

---

## 8. OpenAPI and Frontend Contract

The backend OpenAPI specification is the source of truth for frontend integration.

All public learning endpoints should be represented accurately in OpenAPI.

When changing:

* endpoint paths;
* HTTP methods;
* request models;
* response models;
* enums;
* nullability;
* authentication;
* error responses;

update the OpenAPI contract accordingly.

Do not document behavior that the implementation does not provide.

Do not expose hidden answer data in the OpenAPI lesson-content response.

After an API contract change:

1. verify `/v3/api-docs`;
2. verify Swagger UI when available;
3. report affected frontend contracts;
4. identify whether the change is additive or breaking.

---

## 9. Validation and Error Handling

Reuse the existing exception-handling infrastructure.

Do not introduce a parallel global exception system unless explicitly requested.

Business validation belongs in services or dedicated validators.

Request-shape validation belongs in Bean Validation.

Use specific business exceptions.

Examples:

* `CourseNotFoundException`
* `LessonNotFoundException`
* `ActivityNotFoundException`
* `UnsupportedActivityTypeException`
* `AlreadyEnrolledException`
* `EnrollmentRequiredException`

Do not throw generic `RuntimeException` for expected business failures.

Do not swallow exceptions.

Do not use empty catch blocks.

Do not return stack traces or internal exception details to API clients.

Use stable error codes when the existing project supports them.

---

## 10. Security Rules

Preserve the existing Spring Security and JWT behavior.

Learning endpoints requiring authentication must derive the current user from the established authentication context.

Do not trust `userId` supplied by the client for current-user actions.

For endpoints such as:

```text
GET /api/v1/me/enrollments
POST /api/v1/activities/{activityId}/submissions
```

resolve the authenticated user from the current security context.

Never accept an arbitrary user ID for self-service progress updates unless the endpoint is explicitly administrative and
authorized.

Validate resource ownership and access.

Do not log:

* access tokens;
* refresh tokens;
* passwords;
* password hashes;
* full authentication headers;
* sensitive audio contents;
* private AI prompts containing user information.

Do not weaken authorization to make tests pass.

---

## 11. Testing Requirements

Every new business module must include relevant tests.

At minimum, add tests for:

* service business rules;
* controller API behavior;
* validation;
* repository constraints or custom queries;
* mapping where non-trivial;
* evaluator behavior;
* authorization-sensitive behavior.

Every new controller must have controller tests.

Use the existing project testing style and tools.

Do not introduce a second testing framework.

Controller tests should cover:

* success;
* validation failure;
* not found;
* unauthorized or forbidden behavior when relevant;
* expected response structure.

Service tests should cover:

* main success path;
* duplicate or idempotent behavior;
* invalid state;
* missing dependency;
* boundary conditions.

Activity evaluator tests should cover:

* correct answer;
* incorrect answer;
* malformed submission;
* unsupported content;
* score calculation;
* pass/fail threshold.

Progress tests should cover:

* first completion;
* repeated submission;
* partial completion;
* full completion;
* recalculation after retry;
* no double counting.

Flyway-related changes should be verified against a clean test database when the project supports integration database
testing.

Do not delete or disable existing tests to make a task pass.

Do not loosen assertions merely to hide a regression.

---

## 12. Documentation Requirements

Every business module folder must contain documentation describing meaningful changes.

Preferred location:

```text
<module>/docs/
```

or follow the existing documentation convention if one already exists.

Documentation should include, when applicable:

* module purpose;
* main entities;
* API endpoints;
* business rules;
* database changes;
* migration notes;
* important design decisions;
* test coverage;
* known limitations;
* frontend contract impact.

For each completed task, update the relevant module documentation.

Do not create repetitive documentation that merely restates class names.

Document decisions that future developers need to understand.

For migration work from the English-speaking application to the learning platform, maintain:

```text
docs/english-to-learning-platform-migration.md
```

Update it with:

* completed phase;
* migrated code;
* remaining legacy code;
* data migration state;
* API compatibility notes;
* rollback considerations.

---

## 13. Legacy English Application Migration

This project already contains English-specific functionality.

Do not rewrite or delete working English features in one large change.

Migration must be incremental.

Preferred strategy:

```text
existing English implementation
→ generic learning abstraction
→ adapt English implementation to generic abstraction
→ verify behavior
→ remove unused legacy code
```

Existing reusable integrations may include:

* Whisper;
* speech-to-text;
* text-to-speech;
* pronunciation evaluation;
* translation;
* AI feedback;
* theory content;
* practice questions;
* audio recording support.

Keep external integration services reusable.

Move English-specific business assumptions out of shared infrastructure.

Examples:

```text
TheoryTopic
→ Lesson or THEORY activity

PracticeQuestion
→ MULTIPLE_CHOICE activity

SpeakingExercise
→ SPEAKING activity

PronunciationEvaluation
→ ActivityEvaluationResult

UserEnglishProgress
→ UserActivityProgress, UserLessonProgress, or UserCourseProgress
```

Do not rename all legacy classes before a working replacement exists.

Do not remove legacy APIs until:

1. the replacement API exists;
2. frontend consumers have migrated;
3. tests pass;
4. data migration is verified;
5. no active imports or calls remain.

When old and new implementations temporarily coexist, clearly document which one is authoritative.

---

## 14. Performance Rules

Do not optimize prematurely, but avoid obvious performance problems.

Check for:

* N+1 queries;
* unnecessary eager loading;
* unbounded list endpoints;
* repeated parsing of the same JSONB content;
* repeated external AI calls;
* duplicate progress recalculations;
* missing indexes for common lookups.

Use pagination for potentially large collections.

Do not load complete course content when only course summaries are required.

Use dedicated summary DTOs.

Do not add Redis or another cache unless:

* the task requires it;
* a measurable repeated query exists;
* invalidation behavior is defined.

Do not add RabbitMQ or asynchronous processing merely to make the architecture appear scalable.

Keep the modular monolith synchronous unless an actual asynchronous requirement exists.

---

## 15. Logging and Observability

Use the existing logging framework.

Log meaningful business and integration events.

Prefer structured values in messages.

Examples:

```java
log.info(
    "Activity submitted: userId={}, activityId={}, activityType={}",
    userId,
    activityId,
    activityType
    );
```

Do not log entire entities or large JSONB content by default.

Do not log secrets or authentication credentials.

Use appropriate levels:

* `DEBUG` for diagnostic implementation detail;
* `INFO` for meaningful completed operations;
* `WARN` for recoverable unexpected conditions;
* `ERROR` for failed operations requiring investigation.

Do not use `System.out.println`.

---

## 16. Code Quality Rules

Use constructor injection.

Prefer `final` dependencies.

Use clear business names.

Avoid abbreviations unless they are established domain terms.

Avoid methods with many unrelated responsibilities.

Extract business rules into focused methods or collaborators.

Do not create abstractions without a concrete use case.

Do not apply design patterns only for appearance.

Do not use `Object` when a meaningful type can be defined.

Do not use unchecked casts to suppress model problems.

Do not use raw collection types.

Do not return mutable internal collections unnecessarily.

Use primitive `boolean` for non-nullable boolean results.

Use `Boolean` only when three-state semantics are required.

Use `equals` for object equality.

Do not compare strings or boxed values using `==`.

---

## 17. Scope Control

Make the smallest safe change that satisfies the task.

Do not refactor unrelated modules.

Do not rename unrelated packages.

Do not reformat entire files unless necessary.

Do not change public APIs outside the requested scope.

Do not change database schema outside the requested module.

Do not add future features while implementing the current phase.

Examples of features that should not be added unless requested:

* recommendations;
* achievements;
* leaderboards;
* social learning;
* microservices;
* event sourcing;
* complex caching;
* distributed locks;
* advanced analytics;
* full admin CMS;
* extra activity types.

---

## 18. Required Workflow Before Editing

Before modifying code:

1. Read this `AGENTS.md`.
2. Read the nearest module-level `AGENTS.md`, if present.
3. Inspect the existing implementation.
4. Inspect related tests.
5. Inspect related Flyway migrations.
6. Inspect related APIs and DTOs.
7. Identify reusable existing code.
8. Identify compatibility risks.
9. Define the smallest affected scope.

For migration tasks, also inspect:

* legacy English-specific modules;
* current frontend-facing APIs;
* existing data model;
* current OpenAPI contract.

Do not assume the architecture document perfectly matches the current database.

Verify the real codebase first.

---

## 19. Required Workflow After Editing

After implementing a change:

1. Run relevant unit tests.
2. Run relevant controller tests.
3. Run relevant integration tests.
4. Run the Maven test suite.
5. Run the Maven verification lifecycle when practical.
6. Review the final Git diff.
7. Confirm no unrelated files changed.
8. Update module documentation.
9. Update migration documentation when relevant.
10. Summarize API contract changes.
11. Report anything that could not be verified.

Preferred commands:

```bash
./mvnw test
./mvnw clean verify
```

Use the repository's actual Maven wrapper or Maven command convention.

Do not claim tests passed unless they were actually executed successfully.

---

## 20. Completion Report

At the end of a task, report:

1. What was implemented.
2. Root cause or design rationale when relevant.
3. Files changed.
4. Database migrations added.
5. API contracts added or changed.
6. Tests added or updated.
7. Commands executed and results.
8. Documentation updated.
9. Remaining risks.
10. Unverified assumptions.

Clearly distinguish:

* completed work;
* deferred work;
* failed verification;
* assumptions.

Do not describe deferred work as completed.

---

## 21. Definition of Done

A backend feature is complete only when applicable conditions are satisfied:

* business rules are implemented;
* entities are not exposed from controllers;
* DTO mappings are explicit;
* validation exists;
* transaction boundaries are correct;
* database migration is safe;
* foreign keys and indexes are reviewed;
* controller tests exist;
* service tests exist;
* Swagger/OpenAPI is accurate;
* relevant documentation is updated;
* existing authentication remains unchanged;
* Maven tests pass;
* production build verification passes;
* final diff contains no unrelated changes.

For a vertical learning-platform slice, completion should include:

```text
User authenticates
→ views a course
→ enrolls
→ opens a lesson
→ receives safe public activity content
→ submits an activity
→ receives evaluation feedback
→ progress is persisted
→ progress remains after reload
```

Do not consider a feature complete when only entities or database tables have been created.
