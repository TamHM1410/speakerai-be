# Course module

Owns courses and their ordered modules.

- Entities: `Course`, `CourseModule`
- Public APIs: list, metadata and content under `/api/v1/courses`
- Tests: repository, service and controller integration tests

## Current changes

- Added course/module JPA mappings using Lombok `@Data`.
- Added the module/lesson/activity content tree with correct-answer filtering.
- Added OpenAPI documentation for all Sprint 1 endpoints.
- Added explicit field-by-field `CourseMapper` mappings using Lombok builders.
