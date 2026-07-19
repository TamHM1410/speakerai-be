# Domain module

Owns the top-level learning-domain catalog.

- Entity: `LearningDomain`
- Repository: `LearningDomainRepository`

## Current changes

- Added the JPA mapping for `learning_domains` using Lombok `@Data`.
- Sprint 1 exposes domains only through course data; there is no standalone domain API.
