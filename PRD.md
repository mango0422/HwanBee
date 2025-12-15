# HwanBee Backend PRD (Spring Boot Microservices)

## Purpose
- Provide secure, reliable banking rails for accounts, deposits, withdrawals, remittances, exchanges, and member management.
- Expose consistent APIs through the `gateway` for web/mobile clients and operational tools.
- Optimize for correctness, observability, and coordinated schema evolution across services.

## Core Domains & Services
- **account**: Account lifecycle, balances, limits, statements.
- **account-domain**: Shared account domain model for other services.
- **deposit**: Inbound funding flows, confirmations, ledger updates.
- **withdrawal**: Outbound payouts, holds, cancellations, limits enforcement.
- **remittance**: Cross-border transfers, quotes, FX application, tracking.
- **exchange**: FX quotes and execution, rate sourcing, slippage control.
- **customer**: Customer profile/auth flows, session/refresh management.
- **member**: Member/KYC domain logic shared by auth services.
- **oauth / authorizationserver**: Identity, token issuance, OIDC/JWKS, policy enforcement.
- **gateway**: Single entrypoint, authN/Z, header mediation, routing, rate limiting.
- **infra**: Shared infra components (Redis/Kafka/config).
- **common**: Shared DTOs/utilities (to be slimmed to essentials).
- **proto-interface**: Protobuf/gRPC contracts shared across services.

## Key User Journeys (Backend Responsibilities)
- Authentication & Session: OIDC/OAuth2, JWT issuance/validation, refresh tokens, MFA hooks.
- Accounts & Balances: Create/close accounts, retrieve balances and limits, provide statements.
- Money In/Out:
  - Deposit: Register intent, confirm settlement, update ledger, expose status.
  - Withdrawal: Validate limits/AML flags, queue/approve, execute payout, allow cancel before execution.
  - Remittance: Quote FX/fees, lock rate window, submit, track, reconcile.
  - Exchange: Live quote retrieval, execution with slippage guard, rate lock timer.
- Approvals & Ops: Queues for withdrawals/remittances; approve/reject with audit trail; apply/remove holds/flags.
- Members & KYC: Verification state, document checklist, risk scoring, notes.
- Reporting: Statement PDF, transaction CSV exports.
- Notifications: Events to email/webhook/ops (via infra queues) with PII-safe payloads.

## Architecture & Integration
- Spring Boot 3.4.x, Java 21 LTS, modular services; Armeria+gRPC where used; HTTP via gateway.
- API Gateway mediates JWT validation, strips sensitive headers, forwards to services.
- Data stores: MySQL for core data, Redis for caching/session, Kafka for async flows (where configured).
- Contract sharing via `proto-interface` and DTOs in `common` (minimize web/JPA coupling).
- Observability: Micrometer/Prometheus; structured logging; distributed tracing (to be standardized).

## Non-Goals (current scope)
- No offline sync.
- No heavy analytics dashboards (basic metrics only).
- No multi-tenant isolation beyond current account/member scoping.

## Quality & Testing
- JUnit 5 across modules; Testcontainers for DB/Kafka/Redis where applicable.
- Contract tests for gateway routing/auth headers; serialization tests for shared DTOs/protos.
- Performance goals: P95 < 500ms for critical mutations (pre-downstream latency), error rate < 1% on validated inputs.

## Release & Ops
- Build via Gradle wrapper; module-scoped tasks (`./gradlew :gateway:test` etc.).
- Docker images per service with jlink-reduced runtime (Java 21).
- CI via Jenkins orchestrator; per-service pipelines triggered on changes.

## Java 21 Upgrade Rationale (applies to Docker/CI/runtime)
- **LTS and feature set**: Java 21 is current LTS with GA virtual threads, structured concurrency APIs, and performance/security updates not in 17.
- **Runtime consistency**: Gradle toolchains already set to 21; Dockerfiles and CI now align to avoid “invalid target release” and classfile version mismatches.
- **Performance**: Virtual threads and improved GC/JIT can reduce latency and thread overhead in reactive and blocking services.
- **Security/Support**: Continued security patches and vendor support align with modern cloud runtimes; avoids EOL risk of 17 in future upgrades.

## Container Base Update
- Distroless base advanced from `gcr.io/distroless/base-debian11` to `gcr.io/distroless/base-debian12` to track the maintained default, receive newer glibc/security updates, and align with the Java 21 toolchain builds. No app code impact expected; rebuild images to pick up the new base.
