# Category module

Owns hierarchical categories used to classify learning courses.

- Entity: `Category`
- Repository: `CategoryRepository`
- Read API: `GET /api/v1/categories?domainId={domainId}`
- Contract: active categories in the requested domain, ordered by `order_index`

An unknown domain returns an empty array. A missing or malformed UUID returns HTTP 400. The existing security configuration is unchanged, so the endpoint requires bearer authentication.

The response uses a manually mapped class DTO and documents nullable parent/description fields. Controller and service tests cover success and query-parameter validation.
