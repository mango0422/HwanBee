# 📦 Infra 모듈 사용 가이드

## 🧾 개요

`infra` 모듈은 BaaS(Banking-as-a-Service) 프로젝트의 인프라 공통 기능을 제공합니다.

* **Redis**: 캐시 저장소로 사용되며, TTL 설정과 기본적인 키/값 조작 기능 제공
* **Kafka**: 이벤트 퍼블리시 및 보상 트랜잭션 발행 지원

Spring Boot 기반 멀티모듈 프로젝트에서 `infra` 모듈을 `implementation project(":infra")`로 추가하면, 별도의 설정 없이 재사용 가능한 인프라 기능을 손쉽게 사용할 수 있습니다.

---

## 📁 모듈 구성

| 패키지 경로                   | 설명                                                                                   |
| ------------------------ | ------------------------------------------------------------------------------------ |
| `baas.infra.core`        | 공통 인터페이스 정의 (`CacheManagerAdapter`, `EventPublisher`, `CompensatableEventPublisher`) |
| `baas.infra.redis`       | Redis 연동 구현체 (`RedisCacheManager`) 제공                                                |
| `baas.infra.kafka`       | Kafka 이벤트 발행기 (`KafkaEventPublisher`, `KafkaCompensatableEventPublisher`) 및 설정 구성    |
| `baas.infra.kafka.model` | 보상 트랜잭션 메시지 구조 정의 (`CompensatableEvent<T>`)                                          |

---

## ⚙️ 설치 및 의존성 추가

다른 모듈(ex. `user-service`, `account-service`)의 `build.gradle`에 다음과 같이 추가합니다:

```gradle
dependencies {
    implementation project(":infra")
}
```

`infra` 모듈에서는 다음 라이브러리를 `api`로 export합니다:

* `spring-boot-starter-data-redis`
* `spring-kafka`
* 테스트용: `spring-kafka-test`, `embedded-redis`

---

## 🧪 사용 방법

### 1. Redis 캐시 – `CacheManagerAdapter`

**기본 사용 예시:**

```java
import baas.infra.core.CacheManagerAdapter;
import org.springframework.stereotype.Service;

@Service
public class SessionCacheService {

    private final CacheManagerAdapter cacheManager;

    public SessionCacheService(CacheManagerAdapter cacheManager) {
        this.cacheManager = cacheManager;
    }

    public void saveSession(String userId, String sessionData) {
        cacheManager.put("session:" + userId, sessionData, 600); // 600초 TTL
    }

    public String getSession(String userId) {
        return cacheManager.get("session:" + userId, String.class);
    }

    public void deleteSession(String userId) {
        cacheManager.delete("session:" + userId);
    }
}
```

> `put()` 메서드는 `"10m"`, `"2h"` 등 문자열 기반 TTL도 지원합니다.

---

### 2. Kafka 일반 이벤트 발행 – `EventPublisher<T>`

```java
import baas.infra.core.EventPublisher;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventService {

    private final EventPublisher<PaymentCompletedEvent> eventPublisher;

    public PaymentEventService(EventPublisher<PaymentCompletedEvent> eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void publishPaymentSuccess(String paymentId) {
        PaymentCompletedEvent event = new PaymentCompletedEvent(paymentId, "SUCCESS");
        eventPublisher.publish("payment.completed", event);
    }
}
```

---

### 3. Kafka 보상 트랜잭션 발행 – `CompensatableEventPublisher<T>`

```java
import baas.infra.core.CompensatableEventPublisher;
import org.springframework.stereotype.Service;

@Service
public class PaymentSagaPublisher {

    private final CompensatableEventPublisher<PaymentCompletedEvent> compensatableEventPublisher;

    public PaymentSagaPublisher(CompensatableEventPublisher<PaymentCompletedEvent> compensatableEventPublisher) {
        this.compensatableEventPublisher = compensatableEventPublisher;
    }

    public void publish(String sagaId, PaymentCompletedEvent event) {
        compensatableEventPublisher.publish("payment.saga.completed", sagaId, "payment-step", event);
    }
}
```

> 메시지는 `CompensatableEvent<T>` 형태로 Kafka에 전송되며, 내부적으로 `sagaId`, `stepName`, `payload`, `timestamp`가 포함됩니다.

---

## ⚠️ 환경설정 주의사항

**💡 이 모듈은 설정을 포함하지 않으며, 사용하는 서비스에서 직접 지정해야 합니다.**

### Redis 설정

```yaml
spring:
  redis:
    host: 192.168.0.151
    port: 6379
```

### Kafka 설정

```yaml
spring:
  kafka:
    bootstrap-servers: http://192.168.0.151:29092,http://192.168.0.151:39092,http://192.168.0.151:49092
```

---

## 📌 향후 계획

| 항목               | 설명                                       |
| ---------------- | ---------------------------------------- |
| Redis 분산락 기능     | `tryLock`, `unlock` 메서드를 포함한 API 추가 예정   |
| Kafka 트랜잭션 발행 지원 | `@Transactional` 연계 + Exactly Once 강화 예정 |
| Kafka 메시지 헤더 지원  | `sagaId`, `stepName` 헤더 전송 기능 추가 고려      |

---

## 💬 문의

* 내부 DM 또는 슬랙 채널을 통해 문의 바랍니다.