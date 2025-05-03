
# 🌀 HwanBee Gateway

Spring Cloud Gateway 기반 API Gateway 서비스

## 📌 목적

마이크로서비스 간 트래픽을 제어하고, 인증 헤더 처리, Rate Limiting, Swagger 경로 Reverse Proxy 등의 역할을 수행합니다.

## ⚙️ 기술 스택

- Java 17
- Spring Boot 3.4.5
- Spring Cloud 2024.0.1
- WebFlux + Security + OAuth2 Resource Server (JWT)
- Redis (Reactive)
- SpringDoc (OpenAPI 3)
- Micrometer + Brave (분산 추적 지원)

---

## 🏗️ 프로젝트 구조

```text
gateway/
├── config/             # 글로벌 CORS 설정
├── filter/             # 요청/응답 필터 (GlobalFilter)
├── resolver/           # KeyResolver (IP 기반)
├── security/           # Security FilterChain, JWT 인증 설정
├── GatewayApplication  # 애플리케이션 진입점
````

---

## 🧩 주요 구성 요소

### 1. 인증 및 헤더 제어

| 클래스                          | 설명                                                                                           |
| ---------------------------- | -------------------------------------------------------------------------------------------- |
| `UserIdHeaderInjectorFilter` | JWT 토큰에서 `sub` 추출 → `X-USER-ID` 헤더 삽입                                                        |
| `RemoveUserIdResponseFilter` | 응답 시 `X-USER-ID` 헤더 제거 (보안 목적)                                                               |
| `GatewaySecurityConfig`      | `SecurityWebFilterChain` 2개 구성:<br/> - Swagger, 로그인 경로는 인증 없이 허용<br/> - `/api/**`는 JWT 인증 필수 |
| `SecurityDebugConfig`        | 필터 체인 로그 출력 (디버깅용)                                                                           |

### 2. Rate Limiting

| 클래스              | 설명                                     |
| ---------------- | -------------------------------------- |
| `IpKeyResolver`  | Redis 기반 속도 제한용 KeyResolver 구현 (IP 기반) |
| application.yaml | `RequestRateLimiter` 전역 필터 적용          |

### 3. CORS

| 클래스                | 설명                                                 |
| ------------------ | -------------------------------------------------- |
| `CorsGlobalConfig` | 모든 Origin/Method/Header 허용 + `credentials=true` 설정 |

### 4. Swagger 연동

| 구성                      | 설명                                           |
| ----------------------- | -------------------------------------------- |
| springdoc 설정            | `/user-api/v3/api-docs` 형태로 reverse proxy 구성 |
| YML 기반 Swagger path 재매핑 | SpringDoc UI → 실제 서비스 문서로 연결                 |

---

## 🔐 JWT 인증 흐름

* Gateway에서만 JWT 파싱 및 인증 수행
* Resource Server 방식으로 `.well-known/jwks.json` 기반으로 검증
* 인증된 요청은 사용자 ID를 `X-USER-ID`로 downstream 서비스에 전달
* downstream에서는 JWT를 직접 검증하지 않음 (Zero Trust 보완)

---

## 🗂️ application.yaml 주요 설정

```yaml
spring:
  application:
    name: gateway
  cloud:
    gateway:
      default-filters:
        - name: RequestRateLimiter
          args:
            key-resolver: "#{@ipKeyResolver}"
            redis-rate-limiter.replenishRate: 10
            redis-rate-limiter.burstCapacity: 20
        - name: RemoveRequestHeader
          args:
            name: Authorization
        - name: RemoveRequestHeader
          args:
            name: X-USER-ID
        - name: RemoveRequestHeader
          args:
            name: X-USER-ROLE
        - name: RemoveResponseHeader
          args:
            name: X-USER-ID
        - name: RemoveResponseHeader
          args:
            name: X-USER-ROLE
      routes:
        - id: user-api
          uri: http://localhost:8081
          predicates:
            - Path=/api/user/**
  security:
    oauth2:
      resourceserver:
        jwt:
          jwk-set-uri: http://localhost:8081/.well-known/jwks.json
          issuer-uri: http://localhost:8081/.well-known/openid-configuration
```

---

## 🧪 실행 방법

```bash
./gradlew bootRun
```

* 기본 포트: `8080`
* Swagger UI: `http://localhost:8080/swagger-ui.html`

---

## ✅ TODO 관리 (연동된 이슈)

* 자세한 구현 목록 및 향후 계획은 [Gateway 기능 구현 이슈](#)를 참고해주세요.

---

## 🗣️ 문의 / 협업

서비스별 포트번호, Role 기반 필터 확장 등에 대한 제안은 언제든 환영합니다.
추가 기능 요청 및 PR도 자유롭게 올려주세요.
