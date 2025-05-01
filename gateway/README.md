# 🛡️ HwanBee Gateway Service

## 📘 개요

이 모듈은 `HwanBee MSA 프로젝트`의 **API Gateway 역할**을 수행합니다.  
외부 요청은 반드시 Gateway를 통해 들어오며, 내부 서비스(User 등)로의 라우팅과 인증 필터링, 로깅, 헤더 제어 등을 담당합니다.

---

## 🗂️ 프로젝트 구조 및 주요 클래스 설명

### 1. `GatewayApplication.java`

- **기능**: 애플리케이션 진입점 (`@SpringBootApplication`)
- `@PostConstruct`에서 `Hooks.onOperatorDebug()` 호출하여 **Reactor 디버깅 스택 추적 활성화**

---

### 2. `CorsGlobalConfig.java`

- **역할**: 전역 CORS 설정 (WebFlux 기반)
- 모든 경로에 대해 `allowedOriginPatterns("*")`, `allowedMethods("*")`, `allowCredentials(true)` 적용
- 실서비스 시에는 `"*"` 대신 `도메인 명시` 필요

---

### 3. `GatewaySecurityConfig.java`

- **역할**: WebFlux 기반 Spring Security 설정
- JWT 기반 인증을 사용하는 **Resource Server 역할**
- `permitAll()`로 Swagger UI 및 `/api/user/**` 경로는 인증 없이 허용
- 그 외 경로는 `.authenticated()`로 보호됨

---

### 4. `SecurityDebugConfig.java`

- **역할**: Spring Security의 WebFlux FilterChain 구조를 **디버깅 시점에 로그로 출력**
- 개발 환경에서 필터 순서 및 구조 확인용

---

### 5. `UserIdHeaderInjectorFilter.java`

- **역할**: 인증된 사용자(`JwtAuthenticationToken`)의 `sub` 값을 추출하여 **요청 헤더에 `X-USER-ID` 추가**
- 내부 서비스에서 `userId`를 헤더로 전달받아 처리 가능
- 순서: `order=0` → 인증 필터 이후 실행

---

### 6. `RemoveUserIdResponseFilter.java`

- **역할**: 응답 헤더에서 `X-USER-ID`를 제거하여 외부로 노출되지 않도록 함
- 민감 정보가 외부에 드러나지 않도록 **보안 고려**한 필터
- 순서: `order=LOWEST_PRECEDENCE` → 마지막에 실행

---

### 7. `IpKeyResolver.java`

- **역할**: Spring Cloud Gateway의 **RateLimiter** 적용 시 클라이언트 식별 키로 IP 사용
- `X-Forwarded-For` 헤더 기반으로 추출
- 설정에서 `${@ipKeyResolver}`처럼 참조 가능

---

## ⚙️ `application.yaml` 설정 요약

```yaml
spring:
  application:
    name: gateway

  cloud:
    gateway:
      routes:
        - id: user-api
          uri: http://localhost:8081
          predicates:
            - Path=/api/user/**
          filters:
            - StripPrefix=2

  security:
    oauth2:
      resourceserver:
        jwt:
          jwk-set-uri: http://localhost:8081/.well-known/jwks.json
          issuer-uri: http://localhost:8081/.well-known/openid-configuration

springdoc:
  api-docs:
    path: /v3/api-docs
  swagger-ui:
    urls:
      - url: /api/user/v3/api-docs
        name: User API

server:
  port: 8080
```

- `/api/user/**` → `http://localhost:8081/**`로 라우팅
- JWT 검증을 위해 `jwk-set-uri`, `issuer-uri` 명시
- Swagger 문서를 Gateway에서 통합해 보여주도록 구성

---

## 🧩 의존성 요약 (`build.gradle`)

```groovy
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-security'
    implementation 'org.springframework.cloud:spring-cloud-starter-gateway'
    implementation 'org.springframework.boot:spring-boot-starter-oauth2-resource-server'
    implementation 'org.springdoc:springdoc-openapi-starter-webflux-ui:2.8.6'
    implementation 'org.springframework.boot:spring-boot-starter-data-redis-reactive'
    implementation 'com.auth0:java-jwt:4.5.0'
    // ...
}
```

- `spring-cloud-starter-gateway`: Gateway 핵심
- `springdoc-openapi-starter-webflux-ui`: Swagger UI 연동
- `spring-boot-starter-oauth2-resource-server`: JWT 인증 필터 자동 등록
- `java-jwt`: JWT 수동 생성 처리 가능

---

## 🔍 로깅 설정 (`logback-spring.xml`)

- `[%X{traceId}] [%X{ip}] [%X{userId}]` → MDC 기반 필드 출력
- Gateway 내부 라우팅 흐름 및 사용자 식별자 로그에 출력 가능
- 예시 로그 패턴:

```text
2025-05-01 12:34:56.789 [reactor-http-nio-1] INFO  baas.gateway.filter.UserIdHeaderInjectorFilter - [123abc] [127.0.0.1] [testuser] ✅ JWT Subject: testuser
```

---

## ✅ 권장 테스트 시나리오

| 요청                                | 설명              | 예상 응답    |
| ----------------------------------- | ----------------- | ------------ |
| `GET /api/user/v3/api-docs`         | Swagger 문서 확인 | OpenAPI JSON |
| `POST /api/user/users/login`        | 로그인 요청       | JWT 반환     |
| `GET /api/user/users/me` (with JWT) | 보호된 사용자 API | 사용자 정보  |

---

## 📌 실무 팁

- 인증된 사용자 ID 전달: `X-USER-ID`를 헤더로 전달하고 응답에서 제거하는 구조는 MSA에서 일반적
- Swagger 문서는 프록시 구조에서도 `/api/{service}/v3/api-docs` 형태로 확장 가능
- Gateway를 통해 로깅 필터, RateLimiter, JWT 인증, 요청 라우팅 등 모든 흐름을 통제 가능
