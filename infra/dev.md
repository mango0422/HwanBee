# HwanBee Infra 기반 보상 트랜잭션(Saga) 개발 가이드

---

## ⚠️ 개발 시 유의사항 (필수 확인)

1. **상태 저장의 일관성 보장**
   - 각 Saga 인스턴스(트랜잭션) 및 Step의 상태(진행, 완료, 실패, 보상 등)는 Redis 등 외부 저장소에 반드시 기록하세요.
   - 단순 메모리 변수로 관리하면 장애 복구 시 데이터 유실 위험이 있습니다.

2. **멱등성 처리**
   - 동일 Saga/Step에 대해 이벤트가 중복으로 도달할 수 있으므로,  
     Redis나 DB의 "Idempotency Key"로 중복 처리를 강제해야 합니다.

3. **보상 트랜잭션 설계**
   - 각 단계(Step)는 반드시 “성공”, “실패”, “보상” 상태로 나누어 관리하고,  
     보상 로직도 서비스 별로 명확히 구현해야 합니다.
   - 보상 트랜잭션 실행 실패에 대한 별도 경고/알람도 반드시 준비하세요.

4. **에러 및 DLT(Dead Letter Topic) 처리**
   - 모든 예외는 명확하게 로깅 및 DLT로 전송되어야 하며,  
     보상 불가/미처리 메시지에 대한 별도의 수동/자동 처리 절차도 필요합니다.

5. **Kafka 및 Redis 설정 확인**
   - 브로커, 토픽 파티션/레플리카, TTL 등은 실제 환경과 일치하도록 조정하고,  
     Trusted Packages 등 보안 설정도 반드시 확인하세요.

---

## 🚦 구현 절차 예시 (Step-by-step)

### 1. **Saga 인스턴스와 Step 모델 정의**
```java
// 예시: Redis 또는 DB에 저장할 Saga 상태 정보
public class RemittanceSagaInstance {
    private String sagaId;
    private List<RemittanceSagaStep> steps; // 각 단계별 상태
    private SagaStatus status;              // 전체 Saga 상태 (진행중, 완료, 실패, 보상중 등)
    private LocalDateTime createdAt;
    // ...getter/setter 생략
}

public class RemittanceSagaStep {
    private String name;
    private StepStatus status; // PENDING, SUCCESS, FAILED, COMPENSATED
    private int executionOrder;
    private LocalDateTime executedAt;
    // ...getter/setter 생략
}
````

### 2. **Kafka 이벤트 발행/수신 구조**

```java
// 보상 가능 이벤트 발행
compensatableEventPublisher.publish(
    "remittance.saga",    // 토픽명
    sagaId,               // 사가 식별자
    "WITHDRAW",           // 스텝명
    new WithdrawEventPayload(...) // 페이로드
);

// @KafkaListener 예시
@KafkaListener(topics = "remittance.saga", groupId = "remittance-group")
public void onSagaEvent(CompensatableEvent<?> event) {
    // 1. Idempotency 체크 (Redis/DB)
    // 2. Step 상태 처리 및 로직 수행
    // 3. 성공 시 다음 스텝 트리거, 실패 시 보상 트리거
}
```

### 3. **상태 기록 및 멱등성 체크**

```java
// Redis 예시
String stepKey = "remittance:saga:" + sagaId + ":step:" + stepName;
if (redis.get(stepKey) != null && redis.get(stepKey).equals("SUCCESS")) {
    // 이미 성공한 스텝이므로 중복 실행 방지
    return;
}
try {
    // Step 비즈니스 로직 실행
    redis.set(stepKey, "SUCCESS", timeout);
} catch (Exception ex) {
    redis.set(stepKey, "FAILED", timeout);
    throw ex;
}
```

### 4. **보상 트랜잭션 트리거 및 실행**

```java
// Step 실패시
compensatableEventPublisher.publish(
    "remittance.saga.compensation",
    sagaId,
    "WITHDRAW_COMPENSATE",
    new WithdrawCompensationPayload(...)
);

// 보상 리스너
@KafkaListener(topics = "remittance.saga.compensation", groupId = "remittance-group")
public void onCompensation(CompensatableEvent<?> event) {
    // Idempotency 체크 후 보상 로직 실행
    // 예외 발생 시 별도 알림 및 재처리 로직 마련
}
```

### 5. **DLT 및 재처리 정책**

* 모든 Step/Compensation 실패 및 재시도 불가 예외 발생시 DLT로 메시지 전송
* DLT 모니터링 및 Slack/메일 등으로 운영 알림 연동 권장

---

## 🧩 **전체 예시 흐름**

1. **송금 요청(Saga 시작) →**
2. **출금 스텝 이벤트 발행 →**
3. **출금 성공시 입금 스텝 이벤트 발행 →**
4. **입금 실패시 출금 보상 이벤트 발행 →**
5. **각 단계별로 Redis에 상태 기록 및 멱등성 체크**
6. **오류 발생시 DLT 및 운영 알림**

---



## ⚠️ 에러 처리(예외 처리) – infra 모듈과 개발자 책임 구분

### 1. **infra 모듈이 자동 지원하는 범위**

#### **Kafka Producer(이벤트 발행)**

* **비동기 발행 성공/실패 처리**

    * 발행 성공: DEBUG 로그 자동 기록
    * 발행 실패: `ProducerExceptionHandler`를 통해 공통 예외 핸들러에서 처리

        * 기본값은 `DefaultProducerExceptionHandler`
        * 로그 기록 + 추가 확장(운영 알림, 모니터링 연동 등)은 커스텀 핸들러로 가능
* **비고:**
  → 발행 실패(예: 브로커 장애, 직렬화 실패)는 자동으로 핸들러가 호출되며,
  **이 단계에서 비즈니스 레벨의 복구/보상 트리거(예: 수동 DLT 발행, 운영자 알림)는 개발자가 ProducerExceptionHandler를 확장해야 함.**

#### **Kafka Consumer(이벤트 수신)**

* **DLT(Dead Letter Topic) 기반 자동 재시도 및 장애 메시지 관리**

    * DLT 옵션(`infra.kafka.dlt.enabled`)에 따라:

        * **DLT 활성:**

            * 지정 횟수 재시도 후, 자동으로 DLT 토픽(원본+Suffix)으로 장애 메시지 전송
            * 재시도 불가 예외도 즉시 DLT 전송
            * DLT는 기본적으로 운영자 관제/수동 재처리 대상으로 사용
        * **DLT 비활성:**

            * 지정 횟수만큼 재시도 후, `ConsumerErrorHandler`의 구현체(기본: 로그만 기록)에서 최종 처리
            * 개발자가 직접 후처리(알림, 폐기 등) 로직 구현 가능
* **재시도 불가 예외:**

    * infra 설정(`not-retryable-exceptions`) 또는 내부 Enum(`NonRetryableErrorType`)에 정의된 예외는
      → 무조건 즉시 DLT 또는 폐기 처리(재시도 없음)
* **오류 컨텍스트 전달:**

    * 모든 예외 상황은 `ErrorContext` 객체에 상세히 기록되어,
      개발자 정의 `ConsumerErrorHandler`에서 활용 가능

#### **Redis/Cache 영역**

* 캐시 put/get/delete 자체에서 발생하는 예외는 런타임에 throw됨
  (별도 infra 레벨에서의 재시도/복구는 없음, 서비스 레이어에서 try-catch 필요)

---

### 2. **개발자가 반드시 구현/확장해야 하는 영역**

#### **비즈니스/서비스 레이어**

* **Kafka 컨슈머(Listener) 메서드 내부**

    * 모든 메시지 처리 로직에 try-catch를 명확히 적용하여
      **비즈니스 로직 실패(예: 입금/출금 실패, 외부 시스템 장애 등)에 따른**
      *보상 트랜잭션 트리거*는 반드시 개발자가 직접 명시해야 함
* **Step별 멱등성 체크**

    * 메시지 중복 수신, 장애 후 재처리 등에 대비해
      반드시 Redis/DB를 통한 Idempotency 체크 코드를 작성해야 함
* **보상 트랜잭션 트리거**

    * Step 실패/오류 시 적합한 보상 이벤트를 직접 발행
    * 보상 자체가 실패할 경우, 추가 경고/알림/수동介입 로직 개발 권장

#### **커스텀 예외/장애 처리**

* **ProducerExceptionHandler, ConsumerErrorHandler**

    * 운영사 알림, Slack/메일 연동, 장애 이벤트 생성 등
      프로젝트 특화 핸들러를 개발하여 빈 등록 가능
    * 예: 장애 발생 시 Sentry, Slack, SMS 연동 등 확장

#### **DLT 및 운영 절차**

* DLT로 이동된 메시지의 **자동/수동 재처리 도구** 구현(운영툴, Batch 등)
* **DLT 모니터링 및 알림 연동**
  (infra 모듈은 DLT 전송까지만 자동, 그 이후는 각 조직의 운영 정책에 따름)

#### **에러 컨텍스트 활용**

* `ErrorContext` 객체에 담기는 상세 정보(토픽, 파티션, 에러 유형 등)를
  운영툴, 장애 관제, 로그 분석 등에 적극 활용해야 함

---

## 🔎 **실제 예시 (코드)**

### **Kafka Listener에서의 권장 에러처리 패턴**

```java
@KafkaListener(topics = "remittance.saga", groupId = "remittance-group")
public void onSagaEvent(CompensatableEvent<?> event) {
    try {
        // 1. 멱등성 체크
        if (isStepProcessed(event.getSagaId(), event.getStepName())) {
            return; // 중복 처리 방지
        }
        // 2. 비즈니스 로직 (예: 출금/입금 요청 등)
        processBusinessStep(event);
        // 3. 성공시 상태 갱신
        updateStepStatus(event.getSagaId(), event.getStepName(), "SUCCESS");
    } catch (NonRetryableBusinessException ex) {
        // infra에 미리 등록된 not-retryable 예외면 즉시 DLT/폐기, 아니면 개발자가 추가 관리
        log.error("Non-retryable business error: " + ex.getMessage(), ex);
        throw ex; // infra가 즉시 DLT 처리
    } catch (Exception ex) {
        // 재시도 대상 (infra에서 자동 재시도, 횟수 초과 시 DLT/폐기)
        log.warn("Saga step processing failed. Will be retried if configured. Error: " + ex.getMessage(), ex);
        throw ex;
    }
}
```

### **Custom ConsumerErrorHandler 예시**

```java
@Component
public class AlertingConsumerErrorHandler implements ConsumerErrorHandler {
    @Override
    public boolean handleError(ErrorContext ctx) {
        // 운영팀 Slack 알림, Sentry 연동 등
        alertOps(ctx);
        // true 반환시 infra에서 추가 처리 없이 종료, false면 infra에서 폐기/로깅
        return false;
    }
}
```

---

## 📝 **정리 – infra 모듈의 에러 처리 지원 한계**

| 구분             |  infra 모듈이 자동 처리  |      개발자 구현/확장 필요      |
| -------------- | :---------------: | :--------------------: |
| Kafka Producer |  발행 실패시 공통 핸들러/로그 | 운영 알림/재처리/Failover 트리거 |
| Kafka Consumer | 재시도/DLT/비동기 에러 전달 |    실제 비즈니스 복구/보상 로직    |
| DLT            |   장애 메시지 DLT로 전송  |     DLT 모니터링/재처리/알림    |
| Redis          | 캐시 단일 작업 에러 throw |    복수 작업시 트랜잭션/오류관리    |
| ErrorContext   |    에러 상세 정보 전달    |        운영툴/관제 활용       |




---

## 📚 참고

* [Saga Pattern Reference – Microsoft Docs](https://learn.microsoft.com/en-us/azure/architecture/reference-architectures/saga/saga)
* [Spring Kafka 공식 문서](https://docs.spring.io/spring-kafka/)
* [Spring Data Redis 공식 문서](https://docs.spring.io/spring-data/redis/docs/current/reference/html/)

---

> 본 문서는 HwanBee infra 기반의 보상 트랜잭션 구현에 대한 실전 예시와 권장 가이드를 담고 있습니다.
> 추가 샘플, 유틸성 코드, 장애대응 사례 등은 팀 내 협업 위키나 별도 문서로 확장 관리 권장.