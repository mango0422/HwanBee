# 게이트웨이 수정 가이드

각 클래스/설정의 문제와 수정 방법을 정리했습니다. 경로는 `gateway/src/main/java` 기준입니다.

## 1) 응답 바디 손실
- 파일: `filter/ResponseWrapperFilter.java`
- 문제: 모든 2xx 응답을 고정 JSON으로 교체해 다운스트림 데이터가 사라짐.
- 수정: 필터를 제거하거나, 의도적으로 래핑해야 하는 극소수 엔드포인트에만 적용. 원본 바디가 없는 경우에만 감싸도록 제한.

## 2) 보안 체인 분할/누락
- 파일: `security/GatewaySecurityConfig.java`
- 문제: 다수의 `SecurityWebFilterChain`으로 `/auth/**`, `/oauth2/**` 등 정책 누락 위험. `Authorization`/`X-USER-*` 헤더 제거도 없음.
- 수정: 공개(JWKS/Swagger) 체인 + 나머지 인증 체인으로 단순화. 예:
  ```java
  @Bean @Order(0)
  SecurityWebFilterChain publicChain(ServerHttpSecurity http) { ... permitAll(); }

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
- YAML `default-filters`에 `RemoveRequestHeader=Authorization,X-USER-ID,X-USER-ROLE` 추가해 인증 헤더는 게이트웨이에서만 처리.

## 3) 위험한 CORS 설정
- 파일: `config/CorsGlobalConfig.java`
- 문제: `allowedOriginPatterns("*")`+`allowCredentials(true)`는 브라우저에서 거부되며 보안상 위험.
- 수정: 허용 오리진을 프로퍼티에서 읽어 명시. 예)
  ```java
  @Value("${cors.allowed-origins}") List<String> origins;
  registry.addMapping("/**")
      .allowedOrigins(origins.toArray(String[]::new))
      .allowedMethods("GET","POST","PUT","PATCH","DELETE","OPTIONS")
      .allowedHeaders("Authorization","Content-Type","Accept","X-Request-Id")
      .allowCredentials(true)
      .maxAge(3600);
  ```
- `application-local.yaml` 등에 기본 오리진 추가.

## 4) 전역 에러 핸들러가 상태코드 숨김
- 파일: `error/GlobalErrorWebExceptionHandler.java`
- 문제: 모든 예외를 500과 고정 메시지로 반환, 실제 상태/바디를 가림.
- 수정: 제거하고 Spring 기본 동작 사용, 또는 `ResponseStatusException` 등만 처리해 원본 상태를 보존하는 매퍼로 변경.

## 5) 프로필/기본값 부재
- 파일: `src/main/resources/application.yaml`
- 문제: 서비스 URI와 JWK가 모두 환경변수 의존이라 로컬/CI 기동 실패. 프로필 분리 없음.
- 수정: `application-local.yaml`에 로컬 기본값 추가, `spring.profiles.active=local`(개발) 사용. 필수 env 목록을 README에 명시.

## 6) 헤더 주입/제거 불일치
- 파일: `filter/UserIdHeaderInjectorFilter.java`, `filter/RemoveUserIdResponseFilter.java`
- 문제: 인증 컨텍스트 없을 때 NPE 위험, 응답 헤더 제거 중복(YAML와 필터 동시).
- 수정: JWT 없을 때 체인 계속, `sub`/`userId` 안전하게 추출. YAML에 `RemoveResponseHeader`를 넣는다면 `RemoveUserIdResponseFilter`는 제거.

## 7) 미구현 레이트 리미팅/Redis
- 파일: `config/RedisClusterClientConfig.java`, `RedisClusterProperties.java`, `resolver/IpKeyResolver.java`, 로깅 클래스
- 문제: 전부 주석 처리; README는 존재한다고 설명.
- 수정: 실제로 Redis 리액티브 클러스터 설정+`RequestRateLimiter`+`IpKeyResolver`를 활성화하거나, 코드/문서를 정리해 제거.

## 8) Reactor 디버그 상시 활성화
- 파일: `GatewayApplication.java`
- 문제: `Hooks.onOperatorDebug()`가 모든 환경에서 실행되어 성능 저하.
- 수정: `local/dev` 프로필에서만 활성화하도록 조건부 실행.

## 9) 테스트 JWT 하드코딩
- 파일: `test/java/baas/gateway/security/GatewaySecurityConfigTest.java`
- 문제: 실제 JWKS 없이 하드코딩 토큰 사용 → 리소스 서버 검증 시 실패.
- 수정: 테스트에서 `ReactiveJwtDecoder`를 `@MockBean`으로 주입하거나 WireMock JWK 세팅 후 서명된 토큰 사용.

## 10) README/Swagger 설정 불일치
- 파일: `README.md`, `application.yaml`(springdoc)
- 문제: 주석 처리된 필터/경로를 문서에 표기, swagger 경로도 실제 라우트와 다름.
- 수정: 활성화된 라우트/필터만 문서화하고, 실제 서비스 문서 경로와 일치하도록 수정 또는 제거.

## 권장 적용 순서
1. `ResponseWrapperFilter` 제거, 보안 체인 단순화 + 헤더 제거 필터 추가.
2. CORS/프로필 기본값 정비.
3. 레이트 리미팅 구현 여부 결정 후 코드/문서 정리.
4. 전역 에러 핸들러/리액터 디버그/테스트 토큰/README 정리.
