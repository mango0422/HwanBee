# Gradle 멀티모듈 점검 리포트 (HwanBee)

현 Gradle 설정의 문제점과 수정 방법을 요약합니다. 경로는 루트 기준.

## 주요 이슈
- 루트 `build.gradle`에서 모든 서브모듈에 Spring Boot를 자동 적용(`subprojects { apply plugin: 'org.springframework.boot' }`)하여 라이브러리 모듈도 부트 팻 Jar로 빌드됨. 기본 `jar`가 비활성화됨.
- Java toolchain이 21로 지정되어 있으나 프로젝트 가이드는 17. 빌드 이미지/CI와 불일치 가능.
- 라이브러리 모듈(`common`, `member`, `account-domain`, `proto-interface`)은 `bootJar` 비활성/`jar` 활성 처리가 없어 기본적으로 부트 아카이브를 생성(일부만 수동 조정).
- 버전 드리프트: MySQL 8.1.0 vs 9.3.0, gRPC 1.70.0 vs 테스트 1.59.0, Micrometer/Prometheus 등 모듈별 상이. 중앙 관리 부재.
- 중복 플러그인 선언: 루트에서 적용했는데 모듈에서도 `spring-boot`/`dependency-management`를 반복, 앱/라이브러리 의도 구분이 흐림.
- 의존 범위 오남용: `common`이 `spring-boot-starter-web`/`data-jpa`를 `api`로 노출해 모든 소비자가 웹/JPA를 강제로 끌어옴.

## 수정 가이드
1) **Spring Boot 자동 적용 제거**
- 루트 `build.gradle`의 `subprojects` 블록에서 Boot 적용을 삭제. Boot는 실제 서비스 모듈(`account`, `customer`, `deposit`, `withdrawal`, `remittance`, `exchange`, `oauth`, `authorizationserver`, `gateway`)에만 플러그인으로 명시.
- 모듈별로 `java`/`java-library`만 적용해 성격을 분리.

2) **라이브러리 Jar 생성**
- 라이브러리 모듈(`common`, `member`, `account-domain`, `proto-interface`, `infra`)에서 `bootJar { enabled = false }`, `jar { enabled = true }` 설정. Boot 플러그인이 불필요하면 제거.
- `java-library`를 유지해 API/implementation 구분.

3) **Java 버전 정렬**
- 루트 toolchain을 17로 변경(`JavaLanguageVersion.of(17)`). 21을 유지하려면 Docker/CI와 전 모듈을 일관되게 21로 맞추고 근거를 문서화.

4) **버전 중앙화**
- 루트 `ext` 또는 버전 카탈로그에 공통 버전(MySQL, gRPC, Armeria, Micrometer/Prometheus, Spring Cloud) 정의.
- gRPC는 서비스/테스트 모두 동일 버전(예: 1.70.0), MySQL 드라이버도 단일 버전(9.3.0 등)으로 통일.
- Spring Cloud BOM은 루트 `dependencyManagement`에서 한 번만 import.

5) **모듈 플러그인 명확화**
- 서비스 모듈: `plugins { id 'org.springframework.boot'; id 'io.spring.dependency-management'; id 'java' }`.
- 라이브러리 모듈: `plugins { id 'java-library' }`만 적용. Spring 설정 프로세서가 필요하면 Boot 없이 `annotationProcessor "org.springframework.boot:spring-boot-configuration-processor"` 추가.

6) **의존 범위 정돈**
- `common` 등 공유 모듈이 웹/JPA를 강제하지 않도록 최소화. 검증 어노테이션 등 필요한 것만 `api`로 노출.
- 공개가 필요한 의존만 `api`, 나머지는 `implementation`.

7) **테스트 기본값 통일**
- 루트의 `useJUnitPlatform()` 설정 유지, 모듈 중복 선언 제거 가능.
- Testcontainers 사용 모듈(oauth, remittance 등)은 루트에서 버전 좌표를 관리해 일관성 유지.

## 제안 패치 개요(미적용)
- 루트 `build.gradle`: Boot 자동 적용 제거, Java 17 설정, 공통 버전/플랫폼 정의.
- 서비스 모듈에만 Boot 플러그인 유지, 라이브러리 모듈은 `bootJar` 비활성/`jar` 활성.
- 버전/플러그인 중복 제거, `common`의 불필요한 스타터 정리.
