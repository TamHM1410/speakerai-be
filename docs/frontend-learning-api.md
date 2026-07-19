# Sprint 1 Course API

All Sprint 1 endpoints are public read-only APIs.

```http
GET /api/v1/courses
GET /api/v1/courses/{courseId}
GET /api/v1/courses/{courseId}/content
```

The list and detail endpoints return course metadata. The content endpoint returns ordered modules, lessons and active activities.

Example content shape:

```json
{
  "courseId": "30000000-0000-0000-0000-000000000001",
  "courseName": "English Communication A1",
  "modules": [
    {
      "id": "...",
      "code": "GREETINGS",
      "name": "Greetings",
      "orderIndex": 1,
      "lessons": []
    }
  ]
}
```

Activity `content` is validated with Gson. Multiple-choice `correctAnswer` is never included in this response. Supported types: `THEORY`, `MULTIPLE_CHOICE`, `SPEAKING`.

OpenAPI:

- `/swagger-ui.html`
- `/v3/api-docs`
