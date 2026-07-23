# Learning platform API

All request/response models are Java classes. Learning JSON uses Google Gson. Authenticated calls use `Authorization: Bearer <token>`.

## Catalog and lesson reads

- `GET /api/v1/domains` — bearer token required by the unchanged security fallback.
- `GET /api/v1/categories?domainId={domainId}` — bearer token required by the unchanged security fallback.
- `GET /api/v1/courses`
- `GET /api/v1/courses/{courseId}`
- `GET /api/v1/courses/{courseId}/content` — typed public activity content is allowlisted.
- `GET /api/v1/lessons/{lessonId}` — bearer token required; typed public activity content is allowlisted.
- `GET /api/v1/roadmaps`
- `GET /api/v1/roadmaps/{roadmapId}`

Course and roadmap GET routes are anonymous/public. The direct domain/category/lesson routes return HTTP 403 without authentication under the existing security configuration. Multiple-choice correct answers and speaking evaluator/model configuration never appear in generic course/lesson read responses.

## Learner

- `POST /api/v1/courses/{courseId}/enroll`
- `GET /api/v1/enrollments/me`
- `POST /api/v1/activities/{activityId}/submit`
- `POST /api/v1/activities/{activityId}/submit-speaking` as multipart audio
- `GET /api/v1/progress/me`
- `GET /api/v1/courses/{courseId}/progress`
- `GET /api/v1/dashboard/me`
- `POST /api/v1/roadmaps/{roadmapId}/start`

Supported activity types are `THEORY`, `MULTIPLE_CHOICE`, and `SPEAKING`. Speaking evaluation returns numeric score and criteria scores; evaluator failures return HTTP 502.

## Admin

`ADMIN` and `SYSADMIN` authorities can create content under `/api/v1/admin/{domains|categories|courses|modules|lessons|activities}` and publish a course through `PATCH /api/v1/admin/courses/{courseId}/status`. Activity JSON is validated before storage.

## OpenAPI

- UI: `/swagger-ui/index.html`
- Specification: `/v3/api-docs`

Both routes are public in Spring Security and bypass JWT filtering.
