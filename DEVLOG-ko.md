# 개발 로그 (HwanBee Backend)

Git 기록과 현재 워킹트리를 연대기 순으로 정리했습니다. 작업 흐름·판단·변경 이유를 포함합니다.

## 타임라인(무엇/왜)

- 초기 스캐폴딩·템플릿 (9d96ed7 → f85556a)
  - Gradle 설정/프로젝트명 수정과 PR·이슈 템플릿을 추가해 기여 규칙 정립.
- 공용/인프라 기반 (9da2eb6 → 02538e5)
  - `ErrorResponse`, `GlobalExceptionHandler` 등 공용 응답/예외 처리 추가.
  - Redis·Kafka 설정, 보상 퍼블리셔, 직렬화 기본값, README로 사용 가이드 정리.
- 고객 인증 기초 (e69ded4, 94817b1)
  - JWT 기반 회원 정보 처리와 가입 DTO로 고객 인증 플로우 시작.
- 게이트웨이 초기 구조 (b375cbf, d7d8367):
  - 게이트웨이 스켈레톤 구성
  - 초기 머지 충돌 해소로 인증/라우팅 작업 준비.
- 사가/인프라 보완 (85a03c5 → 1c6bdae)
  - 인프라 README·직렬화·보상 흐름 개선으로 사가 패턴 지원.
- CI/CD 안정화 라운드 (c0c21a7 → 3213730)
  - Jenkins 자격증명/브랜치 파싱/환경 정리
  - Redis 비밀번호 제거 등으로 변경 모듈 빌드 정확도와 파이프라인 안정 확보.
- 게이트웨이/인증 서버 보강 (474ca4c → 4f80b65)
  - OAuth·송금 경로, 로깅, authserver 보안 설정을 반복 수정해 CI에서 드러난 라우팅/인증 실패 해결.
- 사용자 컨텍스트 정렬 (33fd0db → 7ea835d)
  - `userId` 클레임 타입과 X-USER-ID 처리 일원화, 토큰 파싱 수정으로 다운스트림 컨텍스트 유지.
- 계좌 목록 제공 (088241a, ff6fdbd)
  - 계좌 조회 API 추가 후 서비스/레포지토리 반환 로직 보완.
- 환율 공개 경로 (e19f3ea)
  - 환율 조회를 인증 필터 예외로 설정해 공개 접근 유지.
- OAuth userId 클레임 확장 (0135c46 → d4c735d)
  - OAuth 서버에서 커스텀 userId 클레임 조회 추가.
  - 게이트웨이 필터 생성 PR 병합으로 클레임 전달 보강.
- 환전 사가 정리 (9a3acb2 → dc8b863)
  - 환전 사가 흐름 도입
  - 보상 퍼블리셔/리스너 단순화
  - customer에 Redis 의존 추가.
- Java 21 전환 (2a3fb21)
  - authorizationserver/customer/exchange/루트 Gradle 툴체인을 Java 21로 상향해 새 LTS 대비.

## 워킹트리 변경(미커밋)

- Dockerfiles: 모든 서비스 이미지를 `eclipse-temurin:21-jdk` jlink 기반, distroless `debian12` 베이스로 정렬(Java 21과 일관).
- Jenkins: JDK 21 툴 요구사항 추가로 CI 에이전트와 빌드 도구 버전 일치.
- 문서: 백엔드 PRD(한/영) 추가(Java 21 및 distroless 업그레이드 근거 포함), 멀티모듈/모듈별/게이트웨이 개선 가이드(한/영) 작성.
