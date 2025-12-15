# 모듈별 수정 가이드 (Spring Boot 서비스)

빌드/의존성 관점에서 모듈별로 확인한 문제와 수정 포인트입니다. Gradle 멀티모듈 점검 문서와 함께 활용하세요.

## common (라이브러리)
- 문제: `spring-boot-starter-web`, `data-jpa`를 `api`로 노출해 모든 소비자가 웹/JPA에 종속. 루트에서 Boot 적용으로 부트 Jar 생성 위험.
- 수정: `java-library`로 전환, `bootJar` 비활성/`jar` 활성. 검증 어노테이션 등 최소만 `api`로 두고, 웹/JPA는 서비스 모듈로 이동.

## account-domain (라이브러리)
- 문제: 웹/JPA/시큐리티 의존 포함, 도메인 전용이라면 과함. Boot Jar 위험.
- 수정: `java-library`, `bootJar` 비활성. HTTP 제공 안 하면 웹 스타터 제거, JPA는 엔티티가 있을 때만 유지.

## proto-interface (라이브러리, protobuf)
- 문제: 프로토/라이브러리 설정은 적절하지만 루트에서 Boot 상속.
- 수정: `bootJar` 비활성, `jar` 활성 유지. gRPC 버전은 전역 관리.

## infra (라이브러리)
- 문제: 이미 `bootJar` 비활성/`jar` 활성이나 Boot 플러그인 상속 불필요.
- 수정: Boot 제거, `java-library` 유지. 설정 프로세서만 어노테이션 프로세서로 추가.

## member (라이브러리)
- 문제: 웹/시큐리티/JPA 포함으로 무거움; Boot Jar 위험.
- 수정: `java-library`, `bootJar` 비활성. 공유 도메인 용도라면 JPA만 유지, 웹/시큐리티는 서비스로 이동.

## account (서비스)
- 문제: gRPC 버전 강제/중복, micrometer/prometheus 하드코딩. Boot 플러그인 중복 선언.
- 수정: gRPC/Armeria/메트릭 버전 전역 통일, BOM 사용 검토. 서비스 모듈로서 Boot 명시, 라이브러리 아님.

## deposit / withdrawal (서비스)
- 문제: account와 동일 패턴, deposit은 테스트 gRPC 1.59 vs 메인 1.70. 버전 불일치.
- 수정: gRPC/메트릭 버전 정렬, Boot 명시. Redis/JPA 설정은 필요한 모듈에만 유지.

## remittance (서비스)
- 문제: MySQL 의존 중복, gRPC/Armeria/프로메테우스 버전 로컬 정의, 테스트 의존 무겁고 산재.
- 수정: MySQL 중복 제거, 버전 전역 통합, Boot 명시. 테스트 의존 정리/프로필별 분리.

## exchange (서비스)
- 문제: Spring Cloud BOM 2024.0.0을 모듈 내 선언(다른 모듈과 불일치), 플러그인 중복, H2+MySQL 동시 runtime.
- 수정: Spring Cloud BOM을 루트에서 통합(버전 통일), 플러그인 중복 제거, DB는 프로필 기반(H2는 test 스코프).

## customer (서비스)
- 문제: OAuth2 Authorization Server 스타터와 시큐리티를 함께 사용(역할 불명확), 플러그인 중복.
- 수정: 역할을 명확히 하고 필요한 스타터만 사용. 플러그인은 루트/모듈 한 곳에서만. JWT/crypto 라이브러리는 BOM으로 정렬.

## oauth (서비스)
- 문제: MySQL 9.3.0, testcontainers 1.21.0 등 버전 불일치. Boot 상속.
- 수정: MySQL/TC 버전 전역 통합, Boot 명시. 세션 Redis 설정 점검.

## authorizationserver (서비스)
- 문제: 플러그인 중복, 공용 버전 정렬 필요.
- 수정: 플러그인 적용 위치를 명확히 하고 공통 버전 사용, Boot jar 설정 확인.

## gateway (서비스)
- 상세 가이드는 `gateway/GATEWAY_FIX_GUIDE.md` 참고.

## 테스트/툴체인 공통
- 루트가 Java 21을 강제; 프로젝트 가이드는 17. 컨테이너/CI와 일치하도록 결정 후 통일.
- JUnit Platform은 전역 설정되어 있음; 모듈 중복 선언 제거 가능.

## 버전/플러그인 정리 (공통 적용)
- gRPC/Armeria/Micrometer/Prometheus/MySQL/Testcontainers 버전을 루트나 버전 카탈로그로 일원화.
- Boot는 서비스 모듈에만 적용, 라이브러리는 `java-library` + `bootJar` 비활성.
- Spring Cloud BOM import는 루트 한 곳에서 관리.
