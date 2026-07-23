# Lesson module

Owns ordered lessons inside a course module.

- Entity: `Lesson`
- Read access: included in course content and available at `GET /api/v1/lessons/{lessonId}`

Only active lessons are returned. An inactive or missing lesson returns HTTP 404. This foundation marks all returned active lessons as `available=true`; enrollment/progress-based locking is deferred.

The lesson response is a manually mapped Java class and contains ordered typed public activity content. The existing security configuration is unchanged, so direct lesson reads require bearer authentication. Service and controller tests cover success, safe response shape, validation, and not found.
