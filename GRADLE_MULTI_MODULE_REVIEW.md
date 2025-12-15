# Gradle Multi-Module Review (HwanBee)

Summary of issues in the current Gradle setup and how to fix them. Paths are relative to repo root.

## Key Issues
- Root applies Spring Boot to every subproject (`build.gradle: subprojects { apply plugin: 'org.springframework.boot' }`), so library modules build fat boot jars instead of slim libraries. This also disables the standard `jar` task by default.
- Java toolchain is set to 21 in root; repository guidance targets Java 17. Images/CI may mismatch.
- Library modules (`common`, `member`, `account-domain`, `proto-interface`) do not disable `bootJar`/enable `jar`, so they will publish boot archives by default (except `infra`/`proto-interface` where jar is manually re-enabled).
- Version drift across modules: MySQL driver 8.1.0 vs 9.3.0; gRPC 1.70.0 vs test 1.59.0; Micrometer/Prometheus versions set ad hoc. No central version catalog or platform.
- Duplicate plugin declarations: some modules declare `org.springframework.boot` and `io.spring.dependency-management` again even though root already applies them, increasing maintenance and hiding module intent (app vs library).
- Dependency scope misuse: `common` pulls full `spring-boot-starter-web`/`data-jpa`, making every consumer inherit web/JPA transitively; likely should be API contracts/utilities only.

## Fix Guide
1) **Stop auto-applying Spring Boot to all modules**
- In root `build.gradle`, remove `apply plugin: 'org.springframework.boot'` from `subprojects`. Instead, apply Boot only in service modules (`account`, `customer`, `deposit`, `withdrawal`, `remittance`, `exchange`, `oauth`, `authorizationserver`, `gateway`).
- Leave `java` (or `java-library`) applied per module to make intent clear.

2) **Produce proper library jars**
- In library modules (`common`, `member`, `account-domain`, `proto-interface`, `infra`): set `bootJar { enabled = false }` and `jar { enabled = true }`. Remove Spring Boot plugin if not needed.
- Keep `java-library` for API/implementation separation where appropriate.

3) **Align Java version**
- Change root `java { toolchain { languageVersion = JavaLanguageVersion.of(17) } }`. Ensure module overrides are removed so all share 17 unless there is a strong reason to stay on 21 (update Docker/CI accordingly if you must keep 21).

4) **Centralize versions**
- Define shared versions (MySQL, gRPC, Armeria, Micrometer/Prometheus, Spring Cloud) in root `ext` or a version catalog. Use one gRPC version across service + tests (e.g., 1.70.0) and one MySQL driver version (prefer 9.3.0 or latest compatible).
- Import Spring Cloud BOM once in root `dependencyManagement` for modules that use it, instead of per-module `ext { springCloudVersion }`.

5) **Clarify module plugins**
- Service modules: `plugins { id 'org.springframework.boot'; id 'io.spring.dependency-management'; id 'java' }`.
- Library modules: `plugins { id 'java-library' }` (drop Boot/DM unless you need Spring configuration processing).
- If you need Spring configuration processor in libs, add `annotationProcessor "org.springframework.boot:spring-boot-configuration-processor"` without the Boot plugin.

6) **Tighten dependency scopes**
- Move heavy starters out of `common` if it is meant for shared DTOs/utilities. Keep only what must be transitively exposed (e.g., `spring-boot-starter-validation` for bean validation annotations).
- For API-only modules, use `api` vs `implementation` appropriately to control exposure.

7) **Testing defaults**
- Set `tasks.withType(Test).configureEach { useJUnitPlatform() }` in root (already present) and remove redundant per-module declarations unless module-specific.
- For integration tests with Testcontainers (e.g., `oauth`, `remittance`), standardize versions via root-managed coordinates.

## Suggested Patch Outline (not applied)
- Root `build.gradle`: remove Boot plugin from `subprojects`, set Java 17, add shared version blocks/BOMs.
- Update service modules to apply Boot; update library modules to disable `bootJar` and enable `jar`.
- Consolidate versions and remove duplicate plugin blocks where redundant.
- Slim `common` dependencies to avoid forcing web/JPA onto all consumers.
