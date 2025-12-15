# Dev Log (HwanBee Backend)

Chronological notes combining git history and current working tree, with reasoning and outcomes.

## Timeline (what/why)
- Initial scaffolding & templates (9d96ed7 → f85556a)
  - Bootstrapped Gradle settings/project name; added PR/issue templates and folder layout fixes to normalize contribution flow.
- Common/infra foundations (9da2eb6 → 02538e5)
  - Introduced `ErrorResponse`, `GlobalExceptionHandler`, and response wrappers.
  - Added Redis/Kafka configs plus compensation publisher and serialization defaults; documented usage in infra README.
- Customer auth bootstrap (e69ded4, 94817b1)
  - Implemented JWT-based member info handling and signup DTOs to kick off customer auth flows.
- Gateway initial structure (b375cbf, d7d8367)
  - Created gateway module skeleton and resolved early merge conflicts to prepare for routing/auth setup.
- Saga/infra polish (85a03c5 → 1c6bdae)
  - Refined compensation/Kafka/Redis setup and docs; cleaned comments/constants to make saga usage repeatable.
- CI/CD stabilization waves (c0c21a7 → 3213730)
  - Jenkins: fixed credential IDs, branch parsing, env cleanup; removed Redis password; ensured change detection builds correct modules.
- Gateway/authserver hardening (474ca4c → 4f80b65)
  - Adjusted gateway OAuth/remittance paths, added debug logging, and patched authserver security based on CI failures.
- User context propagation (33fd0db → 7ea835d)
  - Standardized `userId` claim typing; fixed `UserIdHeaderInjectorFilter` token parsing; ensured X-USER-ID reaches downstream services.
- Account list delivery (088241a, ff6fdbd)
  - Added account list controller/service/repository methods; follow-up fixes to return lists correctly.
- FX route allowance (e19f3ea)
  - Excluded FX rate lookups from gateway auth filters to keep them public.
- OAuth userId claim extension (0135c46 → d4c735d)
  - Added custom userId claim retrieval in OAuth server; merged gateway filter creation PRs to propagate the claim.
- Exchange saga refinement (9a3acb2 → dc8b863)
  - Introduced saga transaction flow; simplified `CompensatableEventPublisher` and listeners; added Redis dependency in customer for saga caching.
- Java 21 shift (2a3fb21)
  - Raised Gradle toolchains (root, authorizationserver, customer, exchange) to Java 21 in preparation for runtime/CI alignment.

## Current Working Tree (not yet committed)
- Dockerfiles: Updated all service images to build with `eclipse-temurin:21-jdk` jlink runtime and base distroless `debian12` (user change), aligning containers with Java 21.
- Jenkins: Added JDK 21 tool requirement to ensure CI agents use matching toolchain.
- Docs: Added backend PRDs (`PRD.md`, `PRD-ko.md`) with service scope, quality targets, Java 21 rationale, and distroless base update; added multi-module and module fix guides plus gateway-specific fix guide (Korean/English).
