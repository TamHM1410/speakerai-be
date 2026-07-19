# Lesson module

Owns ordered lessons inside a course module.

- Entity: `Lesson`
- Read access: included in course-detail responses

## Current changes

- Added lesson JPA mapping, passing score and ordering constraints.
- Lessons are loaded as part of the Sprint 1 course-content read model.
- No standalone lesson controller exists yet; therefore no lesson controller test is required yet.
