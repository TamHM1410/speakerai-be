# Swagger / OpenAPI

Swagger is generated locally by `springdoc-openapi`. It does not call GPT, OpenAI or any external AI API.

After starting the backend:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- Configured UI redirect/alias: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- OpenAPI YAML: `http://localhost:8080/v3/api-docs.yaml`

## JWT authentication

1. Obtain an access token from the existing authentication API.
2. Open Swagger UI and click **Authorize**.
3. Paste the token. The scheme is HTTP Bearer JWT.
4. Call enrollment, activity submission or personal-progress APIs.

Course and roadmap GET endpoints are public under the existing security configuration. Domain, category, and direct lesson reads require `bearerAuth` and return HTTP 403 without authentication. Authentication principals are hidden from generated request parameters.

The JWT filter explicitly bypasses Swagger/OpenAPI paths. If the UI was already open when the backend changed, restart the backend and hard-refresh the browser before retrying.

## Implementation

- `OpenApiConfig` defines API metadata and the `bearerAuth` security scheme.
- Controllers use `@Tag`, `@Operation`, `@Parameter`, `@ApiResponse` and `@SecurityRequirement`.
- Public activity content uses a documented `oneOf` schema for theory, multiple-choice, and speaking. Internal answer/evaluator models are absent from the document.
- `application.yml` sets the Swagger UI/API-doc paths and sorting behavior.
- Spring Boot 3.5.x uses springdoc 2.8.x; this Boot 3.5.0 project pins `2.8.9`.
