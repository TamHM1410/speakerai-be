# Domain module

Owns the top-level learning-domain catalog.

- Entity: `LearningDomain`
- Repository: `LearningDomainRepository`
- Read API: `GET /api/v1/domains`
- Contract: active domains ordered by `order_index`

The read response is a manually mapped Java DTO and never exposes the entity. The existing security configuration is unchanged, so this route requires bearer authentication and returns HTTP 403 when unauthenticated.

Controller and service tests cover the response shape and ordered repository method. The generated OpenAPI contract documents the UUID, nullable description/icon, ordering field, and authentication requirement.
