# Module Fix Guides (Spring Boot Services)

Quick findings per module based on current build/config layout. Focus is on build hygiene, dependency consistency, and obvious risks. Use alongside the Gradle multi-module review.

## common (library)
- Issues: Pulls `spring-boot-starter-web` and `data-jpa` as `api`, forcing all consumers to depend on web/JPA. Boot plugin applied via root means it will build a boot jar.
- Fix: Convert to `java-library`, disable `bootJar`/enable `jar`, keep only necessary `api` (e.g., validation annotations). Move web/JPA to service modules that need them.

## account-domain (library)
- Issues: Depends on web/JPA/security; likely intended as domain model only. Boot jar risk.
- Fix: Use `java-library`, disable `bootJar`, remove web starter unless domain truly serves HTTP. Keep JPA only if domain entities live here; otherwise push to service.

## proto-interface (library, protobuf)
- Issues: Correctly uses `java-library` and protobuf plugin, but Boot plugin is inherited from root.
- Fix: Disable `bootJar`, keep `jar` enabled. Ensure shared gRPC version is managed centrally.

## infra (library)
- Issues: Already disables `bootJar`/enables `jar`, but inherits Boot plugin from root unnecessarily.
- Fix: Remove Boot plugin, keep `java-library`; retain config processor via `annotationProcessor`.

## member (library)
- Issues: Uses web/security/JPA in a library; Boot jar risk.
- Fix: Convert to `java-library`, disable `bootJar`, strip web/security unless truly shared. If meant as domain shared lib, keep JPA only and expose DTOs/services carefully.

## account (service)
- Issues: Mixed gRPC versions forced via resolution strategy; micrometer/prometheus versions hardcoded. Boot plugin duplication not needed if root applies correctly. Ensure `bootJar` enabled and `jar` disabled (already).
- Fix: Align gRPC version across all modules (tests too), centralize micrometer/prometheus versions, consider using BOM for gRPC/Armeria.

## deposit / withdrawal (service)
- Issues: Same pattern as account; deposit uses gRPC test 1.59 vs main 1.70; withdrawal similar. Redis/JPA present; no bootJar toggle but Boot inherited.
- Fix: Align gRPC versions, centralize metrics versions, ensure Boot plugin explicitly applied as service (after root cleanup).

## remittance (service)
- Issues: Duplicate MySQL dependency, gRPC/Armeria versions defined locally, heavy test deps. Boot plugin inherited.
- Fix: Deduplicate MySQL, align gRPC/Armeria/prometheus versions globally, mark Boot plugin explicitly, keep `bootJar` on.

## exchange (service)
- Issues: Declares Spring Cloud BOM locally with version 2024.0.0 (root uses 2024.0.1 in gateway). Plugins duplicated. Uses both H2 and MySQL runtime.
- Fix: Centralize Spring Cloud BOM version, avoid duplicating plugins, decide on DB (profile-based) and scope H2 to test.

## customer (service)
- Issues: Uses both `spring-boot-starter-oauth2-authorization-server` and security; depends on `member`/`infra`. Boot plugin duplicated. Redis + MySQL present.
- Fix: Clarify role (auth server vs resource), use only needed starters, consolidate plugin application, manage crypto/jwt libs via BOM where possible.

## oauth (service)
- Issues: MySQL driver 9.3.0; testcontainers 1.21.0. Boot plugin inherited. Session Redis + auth server starter.
- Fix: Align MySQL version across modules, centralize testcontainers version, ensure Boot plugin explicit.

## authorizationserver (service)
- Issues: Plugins duplicated; depends on `member` and `common`. Ensure correct version alignment with other services.
- Fix: Rely on root plugin application only where intended; align dependencies with shared versions; configure Boot jar explicitly.

## gateway (service)
- Separate detailed guide in `gateway/GATEWAY_FIX_GUIDE.md`.

## Testing/Toolchain
- All modules assume Java 21 (root); project guidance prefers 17. Align toolchain and container images. Use JUnit Platform globally (already).

## Version/Plugin Hygiene (apply across modules)
- Use one gRPC/Armeria/Micrometer/Prometheus/MySQL/Testcontainers version via root management or version catalog.
- Apply Spring Boot only to service modules; use `java-library` for shared libs. Disable `bootJar` in libs, enable `jar`.
- Keep Spring Cloud BOM import in one place (root) for cloud-enabled modules.
