# Project Instructions

## 1. Project Overview

This project uses a **business-oriented modular monolith** architecture.

The application is organized by business capability instead of technical layer. Each business module should contain its own entity, repository, service, DTO, mapper, controller, validation, and tests when applicable.

Main business modules:

- `user`
- `authentication`
- `domain`
- `category`
- `course`
- `lesson`
- `activity`
- `enrollment`
- `progress`
- `roadmap`

Do not convert the project into microservices unless explicitly requested.

---

## 2. Instruction Priority

Before making changes, follow instructions in this order:

1. The current user task.
2. The nearest module-level `AGENTS.md`.
3. This project-level `AGENTS.md`.
4. Existing project conventions and patterns.
5. General Spring Boot and Java best practices.

When instructions conflict, the instruction closest to the affected module has higher priority unless it violates an explicit task constraint.

---

## 3. Existing Authentication and User Schema

The authentication and user modules already exist and are considered stable.

Do not modify the following unless the task explicitly requires it:

- `users`
- `user_auth`
- `auth_sessions`
- `hash_password`
- JWT authentication flow
- access-token generation
- refresh-token flow
- session revocation behavior
- login behavior
- registration behavior
- password encoding behavior
- existing Spring Security configuration
- existing authentication endpoints

Do not rename:

- `hash_password`
- existing authentication tables
- existing authentication columns
- existing authentication classes

Do not perform style-only refactoring inside authentication or user modules.

Learning modules must reference a user through the existing `userId`.

Do not add learning-specific fields to the User entity.

Examples of fields that must not be added to User:

- `currentCourseId`
- `currentLessonId`
- `completedLessons`
- `learningProgress`
- `currentStreak`
- `totalLearningSeconds`

These fields belong to learning, enrollment, or progress modules.

---

## 4. Technology Stack

Use the existing project versions and dependencies.

Main stack:

- Java 21
- Spring Boot
- Spring Data JPA
- Hibernate 6
- Spring Security
- PostgreSQL
- Flyway
- Lombok
- Maven
- Jackson
- Bean Validation

Do not add a new library when the existing stack already provides an appropriate solution.

Before adding a dependency:

1. Check whether an equivalent dependency already exists.
2. Check whether Spring Boot or Java provides the required feature.
3. Explain why the new dependency is necessary.

---

## 5. Architecture Rules

### 5.0 Java model consistency

- Use Java classes for all new entities, DTOs, request models, and response models.
- Do not introduce Java `record` types in new code.
- Do not mix class-based and record-based models within a feature.
- Existing legacy records outside the current task do not need unrelated refactoring.
- Prefer Lombok `@Builder` when constructing DTOs and business models.
- Map DTOs manually, field by field, so mappings remain explicit and easy to test.
- Do not introduce automatic mapping libraries when manual mapping is sufficient.
- Avoid long positional constructors in application mapping code.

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
