# Course module

Owns courses and their ordered modules.

- Entities: `Course`, `CourseModule`
- Public APIs: list, metadata and content under `/api/v1/courses`
- Tests: repository, service and controller integration tests

Course list and detail preserve their existing array/JSON shape and add category, thumbnail, status, and ISO-8601 publication metadata. Course content now carries full course metadata, module details, ordered lessons, lesson availability, and typed public activities.

Curriculum loading uses one module query, one batched lesson query, and one batched activity query instead of per-parent reads. `CourseMapper` maps fields explicitly with Lombok builders. The initial lists remain unpaginated for frontend compatibility.

V14 preserves course UUIDs but aligns the seed code from `ENGLISH_A1` to `ENGLISH_COMMUNICATION_A1`. The course endpoints remain public under the unchanged security configuration.
