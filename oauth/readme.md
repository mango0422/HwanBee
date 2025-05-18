# 개발자 가이드 (dev.md)

Spring Security 6.4.3, Spring Authorization Server 1.4.3, Spring Boot 3.4.5 환경에서 OAuth2 인증 서버를 운영·개발하기 위한 권장 설정 및 코드 수정 지침을 정리했습니다.

---

## 1. 프로젝트 설정 (build.gradle)

* **Spring Boot 플러그인 버전**: `3.4.5`
* **Dependency Management**: `io.spring.dependency-management:1.1.7`
* **의존성**:

  ```groovy
  implementation 'org.springframework.boot:spring-boot-starter-oauth2-authorization-server'
  implementation 'org.springframework.boot:spring-boot-starter-security'
  implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
  implementation 'org.springframework.boot:spring-boot-starter-data-redis'
  implementation 'org.springframework.session:spring-session-data-redis'
  implementation 'com.nimbusds:nimbus-jose-jwt'
  ```
* **테스트**: Testcontainers(mysql:8.0.33, junit-jupiter:1.21.0), SpringBootTest

---

## 2. `AuthServerApplication.java`

* **변경 없음**: `@SpringBootApplication` 로 자동 구성 사용
* **추가 고려**: `@EnableConfigurationProperties` 로 커스텀 프로퍼티 바인딩 클래스 등록 가능

---

## 3. `AuditConfig.java`

* **변경 없음**: 그대로 유지
* **참고**: JPA Auditing 활성화로 `@CreatedDate`·`@LastModifiedDate` 동작 보장

---

## 4. `AuthorizationServerConfig.java`

* **RegisteredClient 설정**:

  * 필수 Grant Types: `AuthorizationGrantType.AUTHORIZATION_CODE`, `AuthorizationGrantType.REFRESH_TOKEN`
  * **PKCE**: 운영 환경에서는 `requireProofKey(true)` **활성화** 권장
  * **redirectUri**: Client 등록 시 사용되는 값과 1:1 일치해야 함
  * **TokenSettings**:

    * `accessTokenTimeToLive(Duration.ofMinutes(10))`
    * `refreshTokenTimeToLive(Duration.ofDays(30))`
    * `reuseRefreshTokens(false)` (회전 활성화)

* **JdbcRegisteredClientRepository**:

  * 프로덕션에서는 인메모리 대신 JDBC 저장소 사용 예시 추가

---

## 5. `AuthServerSecurityConfig.java`

* **SecurityFilterChain** 구성:

  1. **Authorization Server**: `@Order(1)`

     ```java
     OAuth2AuthorizationServerConfigurer<HttpSecurity> authorizationServerConfigurer =
         new OAuth2AuthorizationServerConfigurer<>();
     RequestMatcher endpoints = authorizationServerConfigurer.getEndpointsMatcher();

     http
       .securityMatcher(endpoints)
       .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
       .csrf(csrf -> csrf.ignoringRequestMatchers(endpoints))
       .exceptionHandling(ex -> ex.authenticationEntryPoint(
            new LoginUrlAuthenticationEntryPoint("/login")))
       .apply(authorizationServerConfigurer);
     ```
  2. **Resource & API Server**: `@Order(2)`

     ```java
     http
       .securityMatcher("/api/**")
       .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
       .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
     ```
  3. **Form Login & Public**: `@Order(3)`

     ```java
     http
       .authorizeHttpRequests(auth -> auth
           .requestMatchers("/assets/**", "/login", "/error", "/callback").permitAll()
           .anyRequest().authenticated()
       )
       .csrf(AbstractHttpConfigurer::disable)
       .formLogin(Customizer.withDefaults());
     ```
* **AuthorizationServerSettings**:

  ```java
  @Bean
  public AuthorizationServerSettings authorizationServerSettings() {
      return AuthorizationServerSettings.builder()
          .issuer("http://localhost:9000")
          .build();
  }
  ```

---

## 6. `JwkConfig.java`

* **운영 vs. 개발 분리**: `@Profile` 활용
* **프로덕션**: PEM 파일 로드
* **개발/테스트**: 코드 내 자동 키 생성 (RSA 2048 또는 Ed25519)
* **JWKSet URI**: 기본 `/oauth2/jwks` 엔드포인트 제공

---

## 7. `SecurityBeansConfig.java`

* **PasswordEncoder**: `BCryptPasswordEncoder` 사용
* **추가 가능**: `OAuth2TokenCustomizer<JwtEncodingContext>` 빈 정의하여 토큰 클레임 커스터마이즈

---

## 8. `UserDetailsConfig.java`

* **UserDetailsService**: JPA 기반 `UserRepository` 사용
* **권장**: `DaoAuthenticationProvider` 빈 명시적 등록(스프링 부트 자동 등록 시 필요한 경우)

---

## 9. `CallbackController.java`

* 개발 편의용, 운영 환경에서는 제거 또는 `@Profile("dev")` 적용

---

## 10. `UserController.java` / `UserService.java`

* **회원가입** API: `/api/users` (`permitAll` 경로)
* **검증**: DTO 유효성 검사 (`@Valid`)
* **비밀번호**: `PasswordEncoder`로 암호화 후 저장
* **추가**: `ExceptionHandler`로 `UsernameNotFoundException` 등 커스텀 에러 응답

---

## 11. CORS 및 HTTPS 설정

* **CORS**: 외부 클라이언트를 위해 `CorsConfigurationSource` 빈 추가
* **HTTPS**: 운영 환경에 TLS 적용, `server.ssl` 설정

---

## 12. 모니터링 & 로깅

* Spring Security 로그: `logging.level.org.springframework.security=DEBUG`
* OAuth2 이벤트: `OAuth2AuthorizationSuccessEvent`, `OAuth2AuthorizationFailureEvent` 리스너 등록

---

## 13. 배포 시 고려사항

* **키 관리**: Vault, KMS 연동
* **ClientSecret 보호**: Hashing 또는 Vault 참조
* **Rate Limiting**: `Bucket4j` 또는 API Gateway 적용
* **Introspection & Revocation**: 필요한 엔드포인트 활성화

---

*이 문서는 OAuth2 인증 서버 개발 및 운영을 위한 가이드로, 실제 서비스 요건에 맞춰 추가 보안·성능 튜닝이 필요합니다.*
