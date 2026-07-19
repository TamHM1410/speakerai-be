# Security module

Owns stateless JWT authentication and HTTP authorization rules.

## Current changes

- Swagger UI, `/v3/api-docs` and other explicitly public GET endpoints bypass JWT parsing.
- This prevents an invalid token retained by Swagger UI from blocking public OpenAPI documents.
- Enrollment, activity submission and personal progress still require JWT authentication.
- `JwtAuthenticationFilterTest` verifies that OpenAPI requests bypass all JWT/database collaborators.
