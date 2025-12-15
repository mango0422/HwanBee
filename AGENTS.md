# Repository Guidelines

## Project Structure & Module Organization
This repo hosts the multi-module Spring Boot 3.4.5 system defined in `settings.gradle`. Domain services (account, customer, deposit, withdrawal, remittance, exchange, member) live in their own directories, while edge modules include `gateway`, `oauth`, `authorizationserver`, `infra`, `common`, and the protobuf library `proto-interface`. Each module stays on the Gradle convention (`src/main/java`, `src/main/resources`, `src/test/java`), with shared contracts living in `common` and `proto-interface`.

## Build, Test, and Development Commands
Use the wrapper: `./gradlew clean build` compiles and packages every service with Java 17, while `./gradlew test` runs the full suite. Target only one module during iteration with commands like `./gradlew :gateway:test`. Boot a service locally via `./gradlew :gateway:bootRun --args="--spring.profiles.active=local"` (swap module and profile as needed), and after proto edits run `./gradlew :proto-interface:generateProto` so downstream services pick up regenerated stubs.

## Coding Style & Naming Conventions
Use 4-space indentation, 120-character lines, and constructor injection. Classes follow UpperCamelCase, methods and fields lowerCamelCase, and constants UPPER_SNAKE_CASE. Stick to package names that mirror the module (e.g., `baas.deposit.*`). Keep configuration in profile-specific YAML such as `account/src/main/resources/application-local.yml`, and prefer kebab-case property keys. Proto filenames stay snake_case while message names are UpperCamelCase.

## Testing Guidelines
JUnit 5 is enabled through `useJUnitPlatform()`. Place unit tests next to the code they cover and name them `<ClassName>Test`; integration or slice tests should end in `IT`. Cover both happy and failure paths for gateway filters, security components, and serialization layers that travel through `common`. When modifying proto contracts, add regression tests that deserialize generated DTOs to avoid breaking consumers, and run `./gradlew test` (or the affected module) before opening a PR.

## Commit & Pull Request Guidelines
Follow the style used in history: `<type>(<scope>): <summary>` such as `fix(oauth): return userId claim`. Reference tickets in the body, list the modules touched, and call out any configuration or proto migrations that require coordination. Pull requests should include: short background, testing evidence (`./gradlew test` or equivalent), screenshots/logs if behavior is visible, and explicit notes about new environment variables.

## Security & Configuration Tips
Never commit secrets; use environment variables or untracked `application-local.yml`. Modules that handle identity (`oauth`, `authorizationserver`) and boundary filtering (`gateway`) must audit new headers or tokens—log only non-sensitive identifiers. When editing the proto library, regenerate clients and bump dependent services within the same change to prevent skew, and keep certificates or keys under ignored paths such as `infra/certs`.
