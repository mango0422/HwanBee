## AuthServerApplication.java

**위치**: `baas/auth/AuthServerApplication.java`

* **역할**: Spring Boot 애플리케이션의 진입점
* **주요 내용**:

  * `@SpringBootApplication` 어노테이션으로 설정, 컴포넌트 스캔 및 자동 설정 활성화
  * `main` 메서드에서 `SpringApplication.run()` 호출로 애플리케이션 기동

---

## AuditConfig.java

**위치**: `baas/auth/config/AuditConfig.java`

* **역할**: JPA 감사를 활성화
* **주요 내용**:

  * `@EnableJpaAuditing`으로 `@CreatedDate`, `@LastModifiedDate` 애노테이션 처리

---

## AuthorizationServerConfig.java

**위치**: `baas/auth/config/AuthorizationServerConfig.java`

* **역할**: OAuth2 클라이언트 등록 및 토큰 정책 설정
* **주요 내용**:

  * `RegisteredClientRepository` 빈 정의
  * `moamoa-client` 등록:

    * Grant Type: Authorization Code, Refresh Token
    * Redirect URI: `http://localhost:8080/login/oauth2/code/moamoa`
    * 스코프: `read`, `write`
    * 토큰 만료 시간 설정 (Access: 10분, Refresh: 30일)
    * Refresh Token 회전 활성화 (`reuseRefreshTokens=false`)
  * PKCE 강제 설정(`requireProofKey`)은 테스트 환경 편의를 위해 주석 처리됨

---

## AuthServerSecurityConfig.java

**위치**: `baas/auth/config/AuthServerSecurityConfig.java`

* **역할**: 보안 필터 체인 구성
* **주요 내용**:

  1. **Authorization Server 체인** (`/oauth2/**`)

     * `OAuth2AuthorizationServerConfigurer`를 적용하여 OAuth2 엔드포인트 보호
     * CSRF 검사 제외, 로그인 EntryPoint 설정
  2. **기본 보안 체인**

     * `/api/users`, 정적 리소스, 로그인 페이지는 인증 없이 접근 허용
     * CSRF 비활성화 (`csrf(AbstractHttpConfigurer::disable)`)
     * 폼 로그인 설정

3. `AuthorizationServerSettings` 빈:

   * `issuer` URL 설정 (`http://localhost:9000`)

---

## JwkConfig.java

**위치**: `baas/auth/config/JwkConfig.java`

* **역할**: JWKSource 빈 생성 (JWT 서명·검증용 키 제공)
* **주요 내용**:

  * **테스트용 RSA 키 생성**

    * `KeyPairGenerator`로 2048 비트 RSA 키페어 생성
    * `RSAKey` 객체로 래핑하여 JWK Set에 추가
  * (주석 처리된 프로덕션용 PEM 로드 코드 포함)
  * `@Bean`으로 `JWKSource<SecurityContext>` 반환

---

## SecurityBeansConfig.java

**위치**: `baas/auth/config/SecurityBeansConfig.java`

* **역할**: Security 관련 빈 정의
* **주요 내용**:

  * `PasswordEncoder` 빈 정의 (`BCryptPasswordEncoder`)

---

## UserDetailsConfig.java

**위치**: `baas/auth/config/UserDetailsConfig.java`

* **역할**: Spring Security 사용자 조회 서비스 설정
* **주요 내용**:

  * `UserDetailsService` 빈 정의
  * DB 조회(`UserRepository.findByUsername`) 후, Spring Security `User` 객체 생성
  * `roles` 를 `SimpleGrantedAuthority` 리스트로 변환

---

## CallbackController.java

**위치**: `baas/auth/controller/CallbackController.java`

* **역할**: 개발 편의를 위한 인가 코드 수신 엔드포인트
* **주요 내용**:

  * `/callback` GET 매핑
  * `code`, `state` 파라미터를 받아 브라우저에 표시

---

## UserController.java

**위치**: `baas/auth/controller/UserController.java`

* **역할**: 사용자 관리 REST API
* **주요 내용**:

  * `POST /api/users`: 회원가입 요청 처리 (`UserCreateRequest` → `UserResponse`)
  * `GET /api/users/{username}`: 사용자 정보 조회

---

## DTO (UserCreateRequest, UserResponse)

**위치**: `baas/auth/dto/UserCreateRequest.java`, `UserResponse.java`

* **UserCreateRequest**

  * `record` 타입
  * 유효성 검증 애노테이션(`@NotBlank`, `@Size`, `@Email`)
* **UserResponse**

  * `record` 타입
  * `id`, `username`, `email`, `fullName`, `roles`, `enabled`, `createdAt`, `updatedAt`

---

## Entity (User, Role, RolesConverter)

**위치**: `baas/auth/entity/User.java`, `Role.java`, `RolesConverter.java`

* **User**

  * JPA 엔티티: `users` 테이블 매핑
  * 필드: `id`, `username`, `password`, `email`, `fullName`, `roles`, `enabled`, `createdAt`, `updatedAt`
  * Lombok: `@Getter`, `@Builder`, 기본 생성자 등
  * JPA Auditing: `@CreatedDate`, `@LastModifiedDate`
  * `@Builder.Default` 로 `enabled=true`
* **Role**

  * `enum` 타입: `ROLE_USER`, `ROLE_ADMIN`, `ROLE_MANAGER`
* **RolesConverter**

  * JPA `AttributeConverter` 구현
  * `Set<Role>` ↔ CSV 문자열 변환

---

## Repository (UserRepository)

**위치**: `baas/auth/repository/UserRepository.java`

* **역할**: `User` 엔티티 CRUD
* **주요 내용**:

  * `JpaRepository<User, Long>` 상속
  * `findByUsername(String)` 메서드 정의

---

## Service (UserService)

**위치**: `baas/auth/service/UserService.java`

* **역할**: 비즈니스 로직
* **주요 내용**:

  * `createUser(UserCreateRequest)`

    * 비밀번호 암호화(`passwordEncoder.encode`)
    * 기본 권한(`ROLE_USER`) 설정
    * 저장 후 `UserResponse` 반환
  * `getByUsername(String)`

    * 사용자 조회 후 `UserResponse` 반환
