# HwanBee 백엔드 시스템 PRD (Product Requirements Document)

## 1. 프로젝트 개요

### 1.1 프로젝트 비전
HwanBee는 마이크로서비스 아키텍처 기반의 차세대 디지털 뱅킹 백엔드 플랫폼입니다. 국내외 금융 거래, 환전, 송금 등 핵심 뱅킹 서비스를 안전하고 확장 가능한 방식으로 제공하는 것을 목표로 합니다.

### 1.2 핵심 가치 제안
- **정확성**: Saga 패턴 기반 분산 트랜잭션으로 금융 거래의 일관성 보장
- **확장성**: 독립적으로 배포/확장 가능한 마이크로서비스 구조
- **보안성**: OAuth2/JWT 기반 인증/인가, 역할 기반 접근 제어
- **관찰성**: Prometheus/Micrometer 메트릭, 구조화된 로깅으로 운영 가시성 확보
- **신뢰성**: Kafka 기반 이벤트 드리븐 아키텍처로 비동기 처리 및 보상 트랜잭션 지원

### 1.3 프로젝트 범위
- **현재 범위**:
  - 원화(KRW) 및 외화(FCY) 계좌 관리
  - 입출금 서비스
  - 국내 송금 서비스
  - 실시간 환전 서비스
  - OAuth2 기반 사용자 인증/인가
  - API Gateway를 통한 단일 진입점

- **향후 확장 가능성**:
  - 국제 송금 (SWIFT 연동)
  - 대출/신용 서비스
  - 투자/자산 관리
  - 오픈뱅킹 API 제공

---

## 2. 타겟 사용자 분석

### 2.1 주요 사용자 그룹

#### 사용자 그룹 1: 일반 개인 사용자
- **특징**:
  - 디지털 네이티브 세대 (20-40대)
  - 모바일 우선 금융 서비스 선호
  - 빠르고 간편한 송금/환전 니즈
- **주요 니즈**:
  - 실시간 계좌 잔액 조회
  - 간편 송금 (QR, 계좌번호)
  - 우대 환율로 외화 환전
  - 거래 내역 추적 및 알림
- **페인 포인트**:
  - 기존 은행의 복잡한 인증 절차
  - 높은 환전 수수료
  - 송금 지연

#### 사용자 그룹 2: 소상공인/프리랜서
- **특징**:
  - 해외 거래 빈번 (구매, 용역 대금 수령)
  - 다중 통화 관리 필요
  - 비즈니스 계좌 분리 관리
- **주요 니즈**:
  - 다중 통화 계좌 지원
  - 거래 내역 엑스포트 (회계 연동)
  - 대량 송금 기능
  - API 연동 가능성
- **페인 포인트**:
  - 환전/송금 시간 제약
  - 불투명한 수수료 구조
  - 계좌 개설 절차 복잡

#### 사용자 그룹 3: 핀테크 파트너사 (B2B)
- **특징**:
  - HwanBee의 BaaS(Banking as a Service) API 활용
  - 자사 앱에 금융 기능 임베딩
  - 대량 트랜잭션 처리
- **주요 니즈**:
  - RESTful/gRPC API 접근
  - OAuth2 클라이언트 자격증명 인증
  - 실시간 웹훅 알림
  - SLA 보장 (가용성, 응답시간)
- **페인 포인트**:
  - API 문서 부족/불일치
  - Rate limiting으로 인한 서비스 제한
  - 트랜잭션 실패 시 보상 처리 복잡성

### 2.2 사용자 페르소나

**페르소나 1: 김민준 (27세, IT 스타트업 직장인)**
- 월 해외 결제 2-3회, 환전 1회
- 모바일 앱으로 주 3회 이상 송금
- 실시간 환율 알림 기능 선호
- 빠른 인증 (생체 인증) 필수

**페르소나 2: 이지은 (34세, 프리랜서 디자이너)**
- 해외 클라이언트로부터 외화 수령 (월 5-10건)
- USD, EUR 계좌 별도 관리
- 원화 환전 타이밍 중요 (환율 추적)
- 거래 내역 PDF/CSV 다운로드 필요

**페르소나 3: 박성호 (CTO, 핀테크 스타트업)**
- HwanBee API로 자사 앱에 송금 기능 구현
- 일 평균 1,000건 이상 트랜잭션
- 99.9% 가용성, P95 응답시간 <500ms 요구
- 실시간 거래 상태 웹훅 수신 필요

---

## 3. 핵심 기능 목록

### 3.1 계좌 관리 (Account Service)

| 기능 | 설명 | 우선순위 |
|------|------|----------|
| **계좌 생성** | KRW/FCY 계좌 개설 (사용자당 다중 계좌 지원) | P0 |
| **계좌 조회** | 계좌 번호로 상세 정보 조회 (잔액, 통화, 상태) | P0 |
| **계좌 목록** | 사용자의 전체 계좌 리스트 조회 | P0 |
| **계좌 인증** | 계좌 비밀번호 검증 (거래 시 2차 인증) | P0 |
| **계좌 검증** | 은행 계좌 소액 입금 검증 (KYC) | P1 |
| **계좌 상태 변경** | 계좌 정지/해지/재활성화 | P1 |
| **거래 한도 설정** | 일일/월간 이체 한도 설정 | P2 |

### 3.2 입금 서비스 (Deposit Service)

| 기능 | 설명 | 우선순위 |
|------|------|----------|
| **즉시 입금** | gRPC 동기 호출로 계좌 잔액 증가 | P0 |
| **입금 내역 조회** | 입금 거래 ID로 상태 조회 | P0 |
| **보상 입금** | Saga 실패 시 입금 롤백 (CompensateDeposit) | P0 |
| **예약 입금** | 지정 시간에 자동 입금 | P2 |

### 3.3 출금 서비스 (Withdrawal Service)

| 기능 | 설명 | 우선순위 |
|------|------|----------|
| **즉시 출금** | gRPC 동기 호출로 계좌 잔액 차감 | P0 |
| **출금 홀드** | 출금 예약 (잔액 확보 후 실행) | P1 |
| **출금 취소** | 미체결 출금 건 취소 | P1 |
| **보상 출금** | Saga 실패 시 출금 롤백 (CompensateWithdraw) | P0 |
| **출금 한도 체크** | 일일 한도 초과 방지 | P0 |

### 3.4 송금 서비스 (Remittance Service)

| 기능 | 설명 | 우선순위 |
|------|------|----------|
| **국내 송금 (비동기)** | Kafka 기반 출금→입금 Saga 오케스트레이션 | P0 |
| **국내 송금 (동기)** | 테스트용 동기 송금 (즉시 결과 반환) | P1 |
| **송금 내역 조회** | 거래 ID로 상태 추적 (PENDING/WITHDRAWN/DEPOSITED/COMPLETED/FAILED) | P0 |
| **송금 취소** | 미체결 송금 취소 (출금 전 상태만) | P2 |
| **멱등성 보장** | clientTransactionId 기반 중복 방지 | P0 |
| **송금 알림** | 송금 완료 시 푸시/이메일 알림 | P2 |

### 3.5 환전 서비스 (Exchange Service)

| 기능 | 설명 | 우선순위 |
|------|------|----------|
| **실시간 환율 조회** | 우리은행 API 연동 실시간 환율 | P0 |
| **KRW→FCY 환전** | 원화 출금 → 외화 입금 Saga | P0 |
| **FCY→KRW 환전** | 외화 출금 → 원화 입금 Saga | P0 |
| **환전 상태 로그** | Saga 단계별 상태 저장 (WITHDRAWAL_INITIATED/KRW_DEBITED/FCY_CREDITED) | P0 |
| **환전 스냅샷** | 거래 시점 환율 정보 저장 | P1 |
| **환율 알림** | 목표 환율 도달 시 알림 | P2 |

### 3.6 인증/인가 (OAuth/Customer Service)

| 기능 | 설명 | 우선순위 |
|------|------|----------|
| **OAuth2 로그인** | Authorization Code Flow + PKCE | P0 |
| **JWT 토큰 발급** | Access Token (10분), Refresh Token (30일) | P0 |
| **JWKS 엔드포인트** | JWT 서명 검증용 공개 키 제공 | P0 |
| **토큰 갱신** | Refresh Token Rotation | P0 |
| **사용자 등록** | 신규 사용자 생성 (username, email, password) | P0 |
| **역할 기반 접근제어** | USER/ADMIN 역할 관리 | P1 |
| **다중 인증 (MFA)** | OTP/생체 인증 추가 | P2 |

### 3.7 API Gateway

| 기능 | 설명 | 우선순위 |
|------|------|----------|
| **JWT 검증** | Spring Security Resource Server 통합 | P0 |
| **헤더 중개** | JWT sub 클레임 → X-USER-ID 헤더 변환 | P0 |
| **Rate Limiting** | IP 기반 요청 제한 (10 req/sec, burst 20) | P0 |
| **라우팅** | 서비스별 경로 라우팅 (/api/accounts → account service) | P0 |
| **CORS 처리** | 프론트엔드 도메인 허용 | P1 |
| **로드 밸런싱** | 서비스 인스턴스 간 부하 분산 | P2 |

---

## 4. 사용자 플로우

### 4.1 신규 사용자 온보딩 플로우

```
[사용자 앱 시작]
    ↓
[회원가입] → POST /api/users
    ↓ (username, email, password)
[OAuth2 로그인] → POST /auth/login
    ↓ (Authorization Code 발급)
[토큰 교환] → POST /oauth2/token
    ↓ (Access Token + Refresh Token 수령)
[계좌 생성] → POST /api/accounts/v1 (with JWT in Authorization header)
    ↓ (KRW 계좌 자동 생성)
[KYC 검증] → POST /api/accounts/v1/verify (소액 입금 검증)
    ↓
[완료] → 계좌 활성화 (ACTIVE 상태)
```

### 4.2 국내 송금 플로우 (비동기)

```
[송금 요청]
    ↓ POST /api/remittance
    │ Body: {
    │   clientTransactionId: "unique-id",
    │   fromAccountNumber: "123456789",
    │   toAccountNumber: "987654321",
    │   amount: 100000,
    │   currency: "KRW"
    │ }
    ↓
[Gateway] JWT 검증 → X-USER-ID 추출
    ↓
[Remittance Service]
    ├─ RemittanceTransaction 생성 (status: PENDING)
    ├─ Kafka 발행: REMITTANCE_INITIATED
    ├─ gRPC 호출: WithdrawService.Withdraw()
    │   └─ 출금 성공 → status: WITHDRAWN
    ├─ gRPC 호출: DepositService.Deposit()
    │   └─ 입금 성공 → status: DEPOSITED
    ├─ Kafka 발행: REMITTANCE_COMPLETED
    └─ status: COMPLETED

[사용자] → 송금 완료 푸시 알림 수신

실패 시:
    ├─ Kafka 발행: WITHDRAWAL_COMPENSATION_REQUIRED
    ├─ gRPC 호출: WithdrawService.CompensateWithdraw()
    └─ status: FAILED
```

### 4.3 환전 플로우 (KRW → USD 예시)

```
[환전 요청]
    ↓ POST /api/exchange/v1/currency_exchange
    │ Body: {
    │   krwAccountNumber: "123456789",
    │   fcyAccountNumber: "USD-987654321",
    │   amount: 1000000,
    │   fromCurrency: "KRW",
    │   toCurrency: "USD"
    │ }
    ↓
[Exchange Service]
    ├─ Saga ID 생성 (예: EXC-20251216-123456)
    ├─ ExchangeStateLog: WITHDRAWAL_INITIATED
    ├─ 우리은행 API 호출 → 실시간 USD/KRW 환율 조회 (예: 1300)
    ├─ 환전 금액 계산: 1,000,000 KRW / 1300 = 769.23 USD
    ├─ Kafka 발행: KrwDebitEvent (compensatable)
    ├─ gRPC: WithdrawService.Withdraw(krwAccount, 1,000,000 KRW)
    │   └─ 출금 성공 → ExchangeStateLog: KRW_DEBITED
    ├─ Kafka 발행: FcyCreditEvent
    ├─ gRPC: DepositService.Deposit(fcyAccount, 769.23 USD)
    │   └─ 입금 성공 → ExchangeStateLog: FCY_CREDITED
    ├─ Kafka 발행: EXCHANGE_COMPLETED
    └─ ExchangeRequestSnapshot 저장 (환율, 시간 기록)

[사용자] → 환전 완료 및 잔액 업데이트 확인
```

### 4.4 계좌 조회 플로우

```
[사용자] 계좌 목록 요청
    ↓ GET /api/accounts/v1/list (Authorization: Bearer <JWT>)
    ↓
[Gateway]
    ├─ JWT 검증 (JWKS 기반 서명 검증)
    ├─ userId 추출 (JWT sub 클레임)
    └─ X-USER-ID: {userId} 헤더 추가
    ↓
[Account Service]
    ├─ X-USER-ID 헤더 읽기
    ├─ DB 조회: SELECT * FROM accounts WHERE userId = {userId}
    │   └─ KRW/FCY 계좌 멀티 DB 라우팅
    └─ Response: [
          { accountNumber: "123", balance: 5000000, currency: "KRW" },
          { accountNumber: "456", balance: 1200.50, currency: "USD" }
        ]
    ↓
[Gateway] Authorization 헤더 제거 후 응답 전달
    ↓
[사용자] 계좌 목록 및 잔액 확인
```

### 4.5 에러 처리 및 보상 플로우

```
[송금 실패 시나리오]
    ├─ 출금 성공 후 입금 실패 케이스
    │   ↓
    │   [RemittanceService]
    │   ├─ Withdrawal 완료 (잔액 차감됨)
    │   ├─ Deposit 호출 실패 (수취 계좌 정지 상태)
    │   ├─ Kafka 발행: DEPOSIT_FAILED
    │   ├─ Compensation 트리거
    │   ├─ gRPC: WithdrawService.CompensateWithdraw()
    │   │   └─ 출금 금액 원복 (잔액 복구)
    │   ├─ RemittanceTransaction.status = FAILED
    │   └─ Kafka 발행: REMITTANCE_COMPENSATION_COMPLETED
    │
    └─ DLT (Dead Letter Topic) 발행
        ├─ 재시도 불가능한 예외 (IdempotencyViolation 등)
        ├─ Kafka DLT 토픽으로 메시지 이동
        └─ 모니터링 시스템 알림 (Prometheus Alert)
```

---

## 5. 기술 스택

### 5.1 백엔드 프레임워크

| 기술 | 버전 | 용도 |
|------|------|------|
| **Java** | 21 LTS | 메인 프로그래밍 언어 (Virtual Threads 지원) |
| **Spring Boot** | 3.4.5 | 마이크로서비스 프레임워크 |
| **Spring Cloud** | 2024.0.1 | Gateway, Config 관리 |
| **Spring Security** | 6.x | OAuth2 Resource Server, JWT 검증 |
| **Spring Data JPA** | 3.4.x | ORM, 리포지토리 추상화 |

### 5.2 데이터베이스 & 캐싱

| 기술 | 버전 | 용도 |
|------|------|------|
| **MySQL** | 8.x | 메인 데이터베이스 (KRW/FCY 계좌, 서비스별 독립 DB) |
| **MySQL Connector/J** | 9.3.0 | JDBC 드라이버 |
| **Redis** | Latest | 캐싱 (환율, 사용자 세션), Rate Limiting |
| **Spring Session** | - | 분산 세션 관리 (Redis 백엔드) |

### 5.3 메시징 & 이벤트

| 기술 | 버전 | 용도 |
|------|------|------|
| **Apache Kafka** | Latest | 비동기 이벤트 처리, Saga 오케스트레이션 |
| **Spring Kafka** | 3.x | Kafka Producer/Consumer 통합 |

### 5.4 서비스 통신

| 기술 | 버전 | 용도 |
|------|------|------|
| **gRPC** | 1.70.0 | 마이크로서비스 간 동기 통신 |
| **Armeria** | 1.32.5 | gRPC 서버/클라이언트, HTTP/2, 메트릭 |
| **Protobuf** | 3.25.1 | gRPC 메시지 직렬화 |

### 5.5 관찰성 & 모니터링

| 기술 | 버전 | 용도 |
|------|------|------|
| **Micrometer** | Latest | 메트릭 추상화 레이어 |
| **Prometheus** | 0.16.0 | 메트릭 수집 및 저장 |
| **SpringDoc OpenAPI** | 3.x | Swagger UI, API 문서 자동 생성 |
| **Logback** | - | 구조화된 로깅 (JSON 포맷) |

### 5.6 보안 & 인증

| 기술 | 버전 | 용도 |
|------|------|------|
| **Spring Authorization Server** | 1.4.x | OAuth2/OIDC 인가 서버 |
| **Nimbus JOSE+JWT** | Latest | JWT 파싱/검증 |
| **BCrypt** | - | 비밀번호 해싱 |

### 5.7 빌드 & 배포

| 기술 | 버전 | 용도 |
|------|------|------|
| **Gradle** | 8.x | 멀티 모듈 빌드 도구 |
| **Docker** | Latest | 컨테이너화 (multi-stage build) |
| **jlink** | Java 21 | 커스텀 JRE 생성 (최적화) |
| **Distroless** | Debian 12 | 최소화된 베이스 이미지 |
| **Jenkins** | Latest | CI/CD 파이프라인 오케스트레이션 |

### 5.8 테스팅

| 기술 | 버전 | 용도 |
|------|------|------|
| **JUnit 5** | Latest | 단위 테스트 프레임워크 |
| **Mockito** | Latest | Mock 객체 생성 |
| **Testcontainers** | Latest | 통합 테스트 (MySQL, Kafka, Redis) |

### 5.9 개발 도구

| 기술 | 버전 | 용도 |
|------|------|------|
| **Lombok** | Latest | 보일러플레이트 코드 생성 |
| **IntelliJ IDEA** | - | 권장 IDE |
| **Git** | - | 버전 관리 |

---

## 6. 데이터 구조

### 6.1 데이터베이스 아키텍처

```
HwanBee 멀티 데이터베이스 전략:
├─ krw_db (원화 계좌 전용)
│   └─ Tables: krw_accounts, krw_products
├─ fcy_db (외화 계좌 전용)
│   └─ Tables: fcy_accounts, fcy_products
├─ deposit_db (입금 서비스)
│   └─ Tables: deposits
├─ withdrawal_db (출금 서비스)
│   └─ Tables: withdrawals
├─ remittance_db (송금 서비스)
│   └─ Tables: remittance_transactions
├─ exchange_db (환전 서비스)
│   └─ Tables: exchange_state_logs, exchange_request_snapshots
└─ oauth_db (인증 서비스)
    └─ Tables: users, registered_clients, oauth2_authorization
```

### 6.2 핵심 엔티티 스키마

#### 6.2.1 KRW Account (원화 계좌)
```sql
CREATE TABLE krw_accounts (
    account_number VARCHAR(20) PRIMARY KEY,
    user_id BIGINT NOT NULL,
    balance DECIMAL(19, 2) NOT NULL DEFAULT 0.00,
    currency_code VARCHAR(3) NOT NULL DEFAULT 'KRW',
    status VARCHAR(20) NOT NULL, -- ACTIVE, SUSPENDED, CLOSED
    product_id BIGINT,
    verification_status VARCHAR(20), -- PENDING, VERIFIED
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);
```

#### 6.2.2 FCY Account (외화 계좌)
```sql
CREATE TABLE fcy_accounts (
    account_number VARCHAR(20) PRIMARY KEY,
    user_id BIGINT NOT NULL,
    balance DECIMAL(19, 4) NOT NULL DEFAULT 0.0000, -- 소수점 4자리 (외화)
    currency_code VARCHAR(3) NOT NULL, -- USD, EUR, JPY, CNY, VND, INR
    status VARCHAR(20) NOT NULL,
    product_id BIGINT,
    verification_status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_user_id_currency (user_id, currency_code),
    INDEX idx_status (status)
);
```

#### 6.2.3 Deposit (입금)
```sql
CREATE TABLE deposits (
    deposit_id VARCHAR(50) PRIMARY KEY,
    account_number VARCHAR(20) NOT NULL,
    amount DECIMAL(19, 4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL, -- PENDING, SUCCESS, FAILED
    parent_transaction_id VARCHAR(50), -- 송금/환전 TX ID 참조
    requester_system VARCHAR(50), -- 요청 시스템 식별
    purpose VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_account (account_number),
    INDEX idx_parent_tx (parent_transaction_id),
    INDEX idx_status (status)
);
```

#### 6.2.4 Withdrawal (출금)
```sql
CREATE TABLE withdrawals (
    withdrawal_id VARCHAR(50) PRIMARY KEY,
    account_number VARCHAR(20) NOT NULL,
    amount DECIMAL(19, 4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL, -- PENDING, SUCCESS, FAILED, CANCELLED
    parent_transaction_id VARCHAR(50),
    requester_system VARCHAR(50),
    purpose VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_account (account_number),
    INDEX idx_parent_tx (parent_transaction_id),
    INDEX idx_status (status)
);
```

#### 6.2.5 Remittance Transaction (송금)
```sql
CREATE TABLE remittance_transactions (
    transaction_id VARCHAR(50) PRIMARY KEY,
    client_transaction_id VARCHAR(100) UNIQUE NOT NULL, -- 멱등성 키
    from_account_number VARCHAR(20) NOT NULL,
    to_account_number VARCHAR(20) NOT NULL,
    amount DECIMAL(19, 4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL, -- PENDING, WITHDRAWN, DEPOSITED, COMPLETED, FAILED
    withdrawal_id VARCHAR(50), -- 출금 TX 참조
    deposit_id VARCHAR(50), -- 입금 TX 참조
    error_message TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_client_tx_id (client_transaction_id),
    INDEX idx_from_account (from_account_number),
    INDEX idx_to_account (to_account_number),
    INDEX idx_status (status)
);
```

#### 6.2.6 Exchange State Log (환전 상태)
```sql
CREATE TABLE exchange_state_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    saga_id VARCHAR(50) NOT NULL,
    state VARCHAR(50) NOT NULL, -- WITHDRAWAL_INITIATED, KRW_DEBITED, FCY_CREDITED, etc.
    detail JSON, -- 상태별 컨텍스트 정보
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_saga_id (saga_id),
    INDEX idx_state (state)
);
```

#### 6.2.7 Exchange Request Snapshot (환전 스냅샷)
```sql
CREATE TABLE exchange_request_snapshots (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    saga_id VARCHAR(50) UNIQUE NOT NULL,
    krw_account VARCHAR(20),
    fcy_account VARCHAR(20),
    amount DECIMAL(19, 4),
    from_currency VARCHAR(3),
    to_currency VARCHAR(3),
    exchange_rate DECIMAL(19, 6), -- 거래 시점 환율
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_saga_id (saga_id)
);
```

#### 6.2.8 User (OAuth2 사용자)
```sql
CREATE TABLE users (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL, -- BCrypt 해시
    email VARCHAR(100) UNIQUE NOT NULL,
    roles VARCHAR(255), -- USER, ADMIN (콤마 구분)
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_username (username),
    INDEX idx_email (email)
);
```

#### 6.2.9 Registered Client (OAuth2 클라이언트)
```sql
CREATE TABLE registered_clients (
    id VARCHAR(100) PRIMARY KEY,
    client_id VARCHAR(100) UNIQUE NOT NULL,
    client_secret VARCHAR(255), -- BCrypt 해시 (confidential client만)
    client_name VARCHAR(255),
    redirect_uris TEXT, -- 콤마 구분
    grant_types TEXT, -- authorization_code, refresh_token, client_credentials
    scopes TEXT, -- read, write, openid
    client_authentication_methods TEXT, -- client_secret_basic, client_secret_post
    authorization_grant_types TEXT,
    token_settings JSON, -- access/refresh token TTL 등
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 6.3 데이터 관계도 (ERD 개념도)

```
┌─────────────┐       ┌──────────────────┐       ┌─────────────┐
│   User      │       │  KRW/FCY Account │       │  Product    │
│─────────────│       │──────────────────│       │─────────────│
│ user_id (PK)│───────│ user_id (FK)     │───────│ product_id  │
│ username    │ 1   * │ account_number   │ *   1 │ (PK)        │
│ password    │       │ balance          │       │ product_name│
│ email       │       │ currency_code    │       │ max_balance │
└─────────────┘       │ status           │       │ interest    │
                      │ product_id (FK)  │       │ rate        │
                      └──────────────────┘       └─────────────┘
                            │
                            │ (참조)
                            ↓
        ┌──────────────────────────────────────────────────┐
        │                                                  │
┌───────┴────────┐   ┌─────────────────┐   ┌──────────────┴─────┐
│  Deposit       │   │  Withdrawal     │   │  Remittance        │
│────────────────│   │─────────────────│   │  Transaction       │
│ deposit_id (PK)│   │ withdrawal_id   │   │ transaction_id (PK)│
│ account_number │   │ (PK)            │   │ from_account       │
│ amount         │   │ account_number  │   │ to_account         │
│ status         │   │ amount          │   │ withdrawal_id (FK) │
│ parent_tx_id   │   │ status          │   │ deposit_id (FK)    │
└────────────────┘   │ parent_tx_id    │   │ status             │
                     └─────────────────┘   └────────────────────┘

        ┌──────────────────────────────────────────┐
        │           Exchange Flow                  │
        ├──────────────────────────────────────────┤
        │  Exchange State Log   Exchange Snapshot  │
        │  ─────────────────   ─────────────────── │
        │  saga_id              saga_id            │
        │  state                exchange_rate      │
        │  detail (JSON)        krw_account        │
        │  created_at           fcy_account        │
        └──────────────────────────────────────────┘
```

### 6.4 Kafka 토픽 구조

```
Kafka Topics:
├─ remittance-events
│   ├─ REMITTANCE_INITIATED
│   ├─ REMITTANCE_WITHDRAWN
│   ├─ REMITTANCE_DEPOSITED
│   ├─ REMITTANCE_COMPLETED
│   └─ REMITTANCE_FAILED
│
├─ exchange-events
│   ├─ WITHDRAWAL_INITIATED
│   ├─ KRW_DEBITED (compensatable)
│   ├─ FCY_CREDITED (compensatable)
│   └─ EXCHANGE_COMPLETED
│
├─ compensation-events
│   ├─ DEPOSIT_COMPENSATION_REQUIRED
│   ├─ WITHDRAWAL_COMPENSATION_REQUIRED
│   └─ COMPENSATION_COMPLETED
│
└─ DLT Topics (Dead Letter)
    ├─ remittance-events-dlt
    └─ exchange-events-dlt
```

### 6.5 Redis 캐시 키 구조

```
Redis Key Patterns:
├─ exchange:rate:{fromCurrency}:{toCurrency} (TTL: 60초)
│   └─ Value: { "rate": 1300.50, "timestamp": "2025-12-16T10:30:00Z" }
│
├─ remittance:status:{transactionId} (TTL: 5분)
│   └─ Value: "COMPLETED"
│
├─ idempotency:{clientTransactionId} (TTL: 10분)
│   └─ Value: "PROCESSED"
│
├─ account:balance:{accountNumber} (TTL: 5분)
│   └─ Value: "5000000.00"
│
├─ rate-limit:ip:{ipAddress} (TTL: 1초 rolling window)
│   └─ Value: request_count
│
└─ spring:session:{sessionId} (TTL: 30분)
    └─ Value: serialized session data
```

---

## 7. 개발 우선순위

### 7.1 Phase 1: MVP (Minimum Viable Product) - 완료됨 ✅

**목표**: 핵심 뱅킹 기능 동작 (현재 상태)

| 항목 | 상태 | 우선순위 |
|------|------|----------|
| OAuth2 인증/인가 서버 구축 | ✅ 완료 | P0 |
| API Gateway (JWT 검증, 라우팅) | ✅ 완료 | P0 |
| 계좌 생성/조회 (KRW/FCY) | ✅ 완료 | P0 |
| 입출금 gRPC 서비스 | ✅ 완료 | P0 |
| 송금 Saga (비동기 Kafka) | ✅ 완료 | P0 |
| 환전 Saga (KRW↔FCY) | ✅ 완료 | P0 |
| 멀티 DB 라우팅 (KRW/FCY) | ✅ 완료 | P0 |
| Docker 멀티 스테이지 빌드 | ✅ 완료 | P0 |
| Jenkins CI/CD 파이프라인 | ✅ 완료 | P0 |

**결과**: 기본 금융 거래 플로우 동작 확인 완료

---

### 7.2 Phase 2: 안정성 & 관찰성 강화 (현재 진행 중) 🔄

**목표**: 프로덕션 레디 상태 달성

| 항목 | 우선순위 | 예상 작업 |
|------|----------|-----------|
| **Distributed Tracing 통합** | P0 | Brave/OTLP 연동, Span ID 전파 |
| **Prometheus Alerting** | P0 | 메트릭 임계값 설정 (Kafka lag, gRPC latency) |
| **통합 테스트 확대** | P0 | Testcontainers 기반 E2E 시나리오 추가 |
| **Saga 보상 로직 강화** | P0 | 모든 실패 케이스에 대한 보상 이벤트 처리 |
| **Rate Limiting 정교화** | P1 | 서비스별/사용자별 차등 한도 적용 |
| **Gradle 빌드 최적화** | P1 | 라이브러리 모듈 독립화, 버전 카탈로그 도입 |
| **API 문서 자동화** | P1 | SpringDoc 통합, 서비스별 Swagger UI 통합 |
| **데이터베이스 인덱스 최적화** | P2 | 쿼리 성능 분석 (EXPLAIN), 복합 인덱스 추가 |

**핵심 KPI**:
- P95 응답시간 <500ms
- 에러율 <1%
- Kafka 컨슈머 lag <10초
- 시스템 가용성 >99.9%

---

### 7.3 Phase 3: 기능 확장 (향후 3-6개월)

**목표**: 사용자 경험 개선 및 부가 기능

| 항목 | 우선순위 | 설명 |
|------|----------|------|
| **거래 내역 조회 API** | P0 | 사용자별 입출금/송금/환전 이력 (페이징, 필터링) |
| **계좌 거래 한도 관리** | P0 | 일일/월간 이체 한도 설정 UI/API |
| **알림 시스템** | P1 | 송금 완료, 환율 도달 시 푸시/이메일 알림 |
| **예약 송금** | P1 | 특정 시간/날짜에 자동 송금 |
| **환율 알림** | P1 | 목표 환율 설정 및 도달 시 알림 |
| **QR 코드 송금** | P2 | QR 코드로 수취인 정보 간편 입력 |
| **대량 송금 (배치)** | P2 | 소상공인 대상, CSV 업로드 일괄 송금 |
| **거래 내역 엑스포트** | P2 | PDF/CSV/Excel 형식 다운로드 (회계 연동) |
| **다중 인증 (MFA)** | P2 | OTP/생체 인증 추가 레이어 |

---

### 7.4 Phase 4: 플랫폼화 (6-12개월)

**목표**: BaaS (Banking as a Service) 제공

| 항목 | 우선순위 | 설명 |
|------|----------|------|
| **파트너 API 포털** | P0 | 개발자용 API 문서, 샌드박스 환경 |
| **Webhook 시스템** | P0 | 거래 이벤트 실시간 파트너사 전송 |
| **API Key 관리** | P0 | 파트너사별 API Key 발급/회전/폐기 |
| **SLA 대시보드** | P1 | 파트너별 API 사용량, 응답시간 모니터링 |
| **국제 송금 (SWIFT)** | P1 | 외부 은행 API 연동 |
| **대출/신용 서비스** | P2 | 신용 평가, 대출 심사 모듈 추가 |
| **투자 서비스 연동** | P2 | 증권사 API 연동 (주식, 펀드 거래) |

---

### 7.5 기술 부채 해결 로드맵

| 항목 | 현재 상태 | 목표 상태 | 우선순위 |
|------|-----------|-----------|----------|
| **Java 버전 통일** | Gradle root: 17, Runtime: 21 | 전체 21로 통일 | P0 |
| **Library 모듈 최적화** | `common` 모듈이 불필요한 starter 의존성 포함 | 순수 라이브러리로 분리 | P1 |
| **버전 카탈로그** | 각 모듈별로 버전 하드코딩 | Gradle Version Catalog 도입 | P1 |
| **Swagger 통합** | 서비스별 개별 Swagger UI | Gateway 통합 API 문서 | P2 |
| **환경 변수 관리** | `.env` 파일 (로컬 전용) | Spring Cloud Config Server | P2 |
| **Database 마이그레이션** | 수동 스키마 관리 | Flyway/Liquibase 도입 | P2 |

---

## 8. 성공 지표 (KPI)

### 8.1 기술 지표

| 지표 | 현재 목표 | 이상적 목표 |
|------|-----------|-------------|
| **API 응답시간 (P95)** | <500ms | <200ms |
| **API 응답시간 (P99)** | <1000ms | <500ms |
| **에러율** | <1% | <0.1% |
| **시스템 가용성** | >99.9% (3 nines) | >99.99% (4 nines) |
| **Kafka 컨슈머 Lag** | <10초 | <1초 |
| **gRPC 타임아웃 발생률** | <0.5% | <0.1% |
| **데이터베이스 쿼리 시간 (평균)** | <50ms | <20ms |

### 8.2 비즈니스 지표

| 지표 | 측정 방법 | 목표 |
|------|-----------|------|
| **일일 활성 사용자 (DAU)** | 고유 로그인 사용자 수 | 10,000명 (1년 내) |
| **거래 성공률** | 완료 건수 / 시도 건수 | >99% |
| **평균 거래 금액** | 총 거래액 / 거래 건수 | 500,000 KRW |
| **송금 완료 시간 (중앙값)** | REMITTANCE_INITIATED → COMPLETED | <5초 |
| **환전 완료 시간 (중앙값)** | WITHDRAWAL_INITIATED → FCY_CREDITED | <10초 |
| **신규 계좌 개설 시간** | 회원가입 → 계좌 활성화 | <2분 |

### 8.3 운영 지표

| 지표 | 측정 방법 | 목표 |
|------|-----------|------|
| **배포 빈도** | 주간 프로덕션 배포 횟수 | 주 2회 이상 |
| **배포 실패율** | 롤백 건수 / 총 배포 건수 | <5% |
| **MTTR (Mean Time To Recovery)** | 장애 발생 → 복구 평균 시간 | <30분 |
| **인시던트 발생 횟수** | 월간 P0/P1 장애 건수 | <2건 |

---

## 9. 리스크 및 제약사항

### 9.1 기술적 리스크

| 리스크 | 영향도 | 완화 방안 |
|--------|--------|-----------|
| **Kafka 브로커 장애** | 높음 | 멀티 브로커 클러스터, 복제 팩터 3, DLT 활용 |
| **데이터베이스 분리로 인한 조인 불가** | 중간 | gRPC로 서비스 간 데이터 조합, CQRS 패턴 고려 |
| **Saga 보상 실패** | 높음 | 보상 이벤트 재시도, DLT 모니터링 알림 |
| **JWT 토큰 탈취** | 높음 | 짧은 Access Token TTL (10분), Refresh Token Rotation |
| **gRPC 타임아웃 누적** | 중간 | Circuit Breaker 패턴, 타임아웃 10초 제한 |

### 9.2 운영적 리스크

| 리스크 | 영향도 | 완화 방안 |
|--------|--------|-----------|
| **Redis 메모리 부족** | 중간 | TTL 설정, Eviction Policy (allkeys-lru), 메모리 모니터링 |
| **데이터베이스 커넥션 풀 고갈** | 높음 | HikariCP 설정 최적화, 슬로우 쿼리 모니터링 |
| **API Rate Limiting으로 인한 사용자 불편** | 중간 | 사용자별 차등 한도, Burst Capacity 20 req/sec |
| **환율 API 장애** | 중간 | 캐시 활용 (60초 TTL), fallback 환율 제공 |

### 9.3 규제 및 컴플라이언스

| 항목 | 요구사항 | 현재 상태 |
|------|----------|-----------|
| **개인정보 보호 (GDPR/PIPA)** | 사용자 데이터 암호화, 동의 관리 | 비밀번호 BCrypt, JWT 암호화 ✅ |
| **금융 거래 감사 추적** | 모든 거래 로그 5년 보관 | 타임스탬프 기록 ✅, 로그 보관 정책 필요 ⚠️ |
| **자금 세탁 방지 (AML)** | 고액 거래 모니터링 | 한도 설정 ✅, AML 모듈 미구현 ⚠️ |
| **KYC (고객 확인)** | 계좌 개설 시 신원 확인 | 소액 입금 검증 ✅, 실명 인증 필요 ⚠️ |

---

## 10. 향후 개선 사항

### 10.1 아키텍처 개선
1. **Service Mesh 도입**: Istio/Linkerd로 서비스 간 통신 관리, mTLS 적용
2. **CQRS 패턴**: 읽기/쓰기 모델 분리로 조회 성능 최적화
3. **Event Sourcing**: 거래 이벤트 완전 재현 가능한 감사 추적
4. **GraphQL Gateway**: 프론트엔드 맞춤형 데이터 조합 API

### 10.2 보안 강화
1. **SIEM 통합**: 실시간 보안 위협 탐지 (Splunk/ELK)
2. **Vault 도입**: 데이터베이스 비밀번호, API Key 중앙 관리
3. **IP 화이트리스트**: 민감한 관리 API에 대한 IP 제한
4. **정기 보안 감사**: 분기별 침투 테스트, 코드 스캔

### 10.3 성능 최적화
1. **CDN 도입**: 정적 리소스 (Swagger UI) 전송 최적화
2. **읽기 전용 복제본**: MySQL Read Replica로 조회 부하 분산
3. **Connection Pooling 조정**: HikariCP 설정 벤치마킹
4. **캐시 워밍**: 애플리케이션 시작 시 자주 사용되는 데이터 미리 로드

### 10.4 개발자 경험 (DX) 개선
1. **OpenAPI Generator**: API 문서에서 클라이언트 SDK 자동 생성
2. **Postman Collection**: API 테스트용 컬렉션 제공
3. **Local Dev Setup**: Docker Compose로 로컬 환경 원클릭 실행
4. **코드 생성기**: gRPC Protobuf → DTO 자동 변환 툴

---

## 11. 결론

HwanBee는 현대적인 마이크로서비스 아키텍처와 이벤트 드리븐 설계를 통해 안전하고 확장 가능한 디지털 뱅킹 플랫폼을 구축했습니다.

**현재 강점**:
- OAuth2/JWT 기반 견고한 인증 체계
- Saga 패턴으로 분산 트랜잭션 일관성 보장
- Kafka를 통한 비동기 처리 및 보상 로직
- gRPC 기반 고성능 서비스 간 통신
- 멀티 데이터베이스 전략으로 도메인 격리

**개선 필요 영역**:
- Distributed Tracing 완전 통합
- 통합 테스트 커버리지 확대
- API 문서 중앙화
- Gradle 빌드 최적화
- 프로덕션 모니터링/알림 체계 강화

본 PRD는 HwanBee 프로젝트의 현재 상태를 정확히 반영하며, Phase 2-4에 걸친 명확한 로드맵을 제시합니다. 각 단계별 우선순위와 KPI를 기반으로 체계적인 개발 진행이 가능합니다.

---

**문서 버전**: 1.0
**작성일**: 2025-12-16
**다음 리뷰 예정**: 분기별 업데이트
