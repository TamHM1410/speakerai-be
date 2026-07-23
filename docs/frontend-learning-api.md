# Learning catalog and lesson read API

Course endpoints remain anonymous/public. The existing security configuration requires a bearer token for domain, category, and direct lesson routes; unauthenticated calls to those routes return HTTP 403.

```http
GET /api/v1/domains
GET /api/v1/categories?domainId={domainId}
GET /api/v1/courses
GET /api/v1/courses/{courseId}
GET /api/v1/courses/{courseId}/content
GET /api/v1/lessons/{lessonId}
```

The list and detail endpoints return course metadata. The content endpoint returns course metadata, ordered modules, available lessons, and active activities. Lists remain unpaginated arrays for compatibility.

Example content shape:

```json
{
  "courseId": "30000000-0000-0000-0000-000000000001",
  "courseCode": "ENGLISH_COMMUNICATION_A1",
  "courseName": "English Communication A1",
  "modules": [
    {
      "id": "...",
      "code": "INTRODUCTIONS",
      "name": "Introductions",
      "orderIndex": 1,
      "lessons": []
    }
  ]
}
```

Activity `content` is a typed public contract. Multiple-choice options are `{id,text}` objects. Correct answers, evaluation criteria, evaluator settings, and internal/model prompts are never included. Supported types are `THEORY`, `MULTIPLE_CHOICE`, and `SPEAKING`.

V14 preserves the existing UUIDs but renames the seeded category/course/module/lesson codes. Clients comparing `ENGLISH_COMMUNICATION`, `ENGLISH_A1`, `GREETINGS`, or `INTRODUCE_YOURSELF` must migrate to the new codes documented in `english-to-learning-platform-migration.md`.

OpenAPI:

- `/swagger-ui/index.html` (with `/swagger-ui.html` as the configured redirect/alias)
- `/v3/api-docs`
