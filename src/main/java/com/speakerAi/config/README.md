# Configuration module

Contains application, JWT, HTTP client and OpenAPI configuration.

## Current changes

- Configured local Swagger/OpenAPI metadata and HTTP Bearer JWT security.
- Upgraded springdoc to `2.8.9`, which includes Spring Boot 3.5.0 API fixes and matches this project's exact Boot version.
- Swagger generation is local and does not call GPT or any external AI service.
