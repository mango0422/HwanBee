# Gateway Fix Guide

This guide lists the concrete code issues in `gateway` and how to fix them. Use it as a checklist when refactoring; file/class names are relative to `gateway/src/main/java`.

## 1) Response body is destroyed
- File: `filter/ResponseWrapperFilter.java`
- Problem: For every 2xx response, the filter replaces the downstream body with a static `SuccessResponse`, so no service data reaches clients.
- Fix: Remove this filter entirely, or scope it to the very few endpoints that expect an envelope and otherwise pass through the original body. If keeping, wrap only when the original body is empty.

## 2) Security chains are fragmented and leaky
- File: `security/GatewaySecurityConfig.java`
- Problems:
  - Multiple `SecurityWebFilterChain`s make it easy to miss paths (`/auth/**`, `/oauth2/**`), and there is no header stripping of `Authorization` or `X-USER-*` before proxying.
  - Permit/deny rules are duplicated, and CSRF is disabled per chain instead of centrally.
- Fix: Collapse to a small set of matchers (JWKS + swagger public; everything else authenticated). Example:
  ```java
  @Bean @Order(0)
  SecurityWebFilterChain publicChain(ServerHttpSecurity http) {
      return http.securityMatcher(pathMatchers("/.well-known/**", "/swagger-ui/**", "/v3/api-docs/**"))
          .csrf(AbstractHttpConfigurer::disable)
          .authorizeExchange(ex -> ex.anyExchange().permitAll())
          .build();
  }

  @Bean @Order(1)
  SecurityWebFilterChain apiChain(ServerHttpSecurity http) {
      return http.securityMatcher(pathMatchers("/**"))
          .csrf(AbstractHttpConfigurer::disable)
          .authorizeExchange(ex -> ex
              .pathMatchers("/api/customers/v1/login", "/api/customers/v1/join",
                            "/api/customers/v1/refresh", "/api/exchange/v1/rate",
                            "/api/exchange/v1/rates").permitAll()
              .anyExchange().authenticated())
          .exceptionHandling(e -> e.authenticationEntryPoint(authEntryPoint)
                                    .accessDeniedHandler(accessDeniedHandler))
          .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
          .build();
  }
  ```
- Also add a Gateway `default-filter` to strip `Authorization`, `X-USER-ID`, and `X-USER-ROLE` before forwarding so only the gateway validates tokens.

## 3) CORS is unsafe and broken with credentials
- File: `config/CorsGlobalConfig.java`
- Problem: `allowedOriginPatterns("*")` + `allowCredentials(true)` is rejected by browsers and is insecure.
- Fix: Read allowed origins from config (e.g., `${CORS_ALLOWED_ORIGINS}` as a comma list) and set explicit methods/headers. Example:
  ```java
  @Value("${cors.allowed-origins}")
  private List<String> allowedOrigins;

  registry.addMapping("/**")
      .allowedOrigins(allowedOrigins.toArray(String[]::new))
      .allowedMethods("GET","POST","PUT","PATCH","DELETE","OPTIONS")
      .allowedHeaders("Authorization","Content-Type","Accept","X-Request-Id")
      .allowCredentials(true)
      .maxAge(3600);
  ```
- Add the property to `application-local.yaml` and docs.

## 4) Global error handler hides real errors
- File: `error/GlobalErrorWebExceptionHandler.java`
- Problem: Converts every exception to HTTP 500 with a generic body, masking downstream status codes and causing clients to mis-handle errors.
- Fix: Remove the handler to use Spring’s defaults, or handle only specific exception types (e.g., `ResponseStatusException`) and preserve status. If you need a global body shape, map known statuses and fall back to the original status code.

## 5) Missing sane defaults and profiles
- File: `src/main/resources/application.yaml`
- Problems: All upstream URLs and JWK URI must be provided via env, so the app and tests fail locally/CI. No profile-specific config.
- Fix:
  - Add `application-local.yaml` with localhost defaults for each service and JWKs.
  - Use `spring.profiles.active=local` for dev, keep secrets in env only.
  - Document required env vars in `README.md`.

## 6) Header injection/stripping inconsistencies
- Files: `filter/UserIdHeaderInjectorFilter.java`, `filter/RemoveUserIdResponseFilter.java`
- Problems: Injector assumes JWT auth always exists; response filter redundantly removes headers when YAML already does. Order is `LOWEST_PRECEDENCE - 1`, but stripping may still occur too late.
- Fix: In injector, guard against missing auth and malformed tokens; prefer `jwtAuth.getToken().getClaim("sub")` fallback. Remove `RemoveUserIdResponseFilter` if you add `RemoveResponseHeader` default filters in YAML to avoid duplication.

## 7) Rate limiting and Redis scaffolding is commented out
- Files: `config/RedisClusterClientConfig.java`, `config/RedisClusterProperties.java`, `resolver/IpKeyResolver.java`, logging classes.
- Problem: Code is commented; README claims rate limiting exists but it does not.
- Fix: Either (a) fully re-enable reactive Redis + `RequestRateLimiter` with `IpKeyResolver`, or (b) delete these classes and scrub the README until rate limiting is implemented.

## 8) Reactor debug enabled in all environments
- File: `GatewayApplication.java`
- Problem: `Hooks.onOperatorDebug()` is enabled globally, hurting prod performance.
- Fix: Enable only for non-prod profiles:
  ```java
  @Value("${spring.profiles.active:}")
  private String profile;

  @PostConstruct
  void enableDebug() {
      if (profile.contains("local") || profile.contains("dev")) {
          Hooks.onOperatorDebug();
      }
  }
  ```

## 9) Tests rely on hard-coded JWT
- File: `src/test/java/baas/gateway/security/GatewaySecurityConfigTest.java`
- Problems: Uses a hard-coded JWT with no running JWKS, so it will fail when resource server validation is active.
- Fix: Use `@MockBean ReactiveJwtDecoder` or configure `spring.security.oauth2.resourceserver.jwt.jwk-set-uri` to a WireMock stub in tests; generate a signed token matching the stubbed key.

## 10) README and Swagger config drift
- File: `README.md`, `application.yaml` (springdoc section)
- Problems: README describes routes and filters that are commented out; swagger URLs in YAML reference `/api/user/v3/api-docs` but no route exists.
- Fix: Update README to match active routes and filters. Align swagger UI links to real upstream docs or remove until upstream services expose them.

## Suggested Fix Order
1. Remove `ResponseWrapperFilter` and tighten `GatewaySecurityConfig` (with header stripping in YAML).
2. Fix CORS configuration and add profile-based configs with defaults.
3. Decide on rate limiting: implement with Redis or delete scaffolding and docs.
4. Remove/adjust `GlobalErrorWebExceptionHandler`; gate Reactor debug to non-prod.
5. Fix tests with a mock JWT decoder; update README/swagger settings.
