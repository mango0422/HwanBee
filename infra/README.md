# 📦 Infra 모듈 사용 가이드

## 개요

`infra` 모듈은 BaaS(Banking-as-a-Service) 프로젝트의 인프라 기능을 제공합니다.

- **Redis**: 캐시 저장소 및 분산락 용도
- **Kafka**: 보상 트랜잭션 및 이벤트 퍼블리시 용도

Spring Boot 기반 멀티모듈 프로젝트에서, 이 `infra` 모듈을 의존성 추가만으로 손쉽게 사용할 수 있습니다.

---

## 모듈 구성

| 패키지 경로        | 설명                                                           |
| :----------------- | :------------------------------------------------------------- |
| `baas.infra.core`  | 공통 인터페이스 (`CacheManagerAdapter`, `EventPublisher`) 제공 |
| `baas.infra.redis` | Redis 연동 구현체 (`RedisCacheManager`) 제공                   |
| `baas.infra.kafka` | Kafka 연동 구현체 (`KafkaEventPublisher`, `KafkaConfig`) 제공  |

---

## 설치 및 의존성 추가

다른 서비스 모듈(`user-service`, `account-service` 등)에서 다음을 추가합니다.

```gradle
dependencies {
    implementation project(":infra")
}
```

※ infra 모듈에서는 내부적으로 다음 라이브러리를 export(api)하고 있습니다.

- `spring-boot-starter-data-redis`
- `spring-kafka`
- 테스트용: `spring-kafka-test`, `embedded-redis`

---

## 사용 방법

### 1. Redis 캐시/분산락 - `CacheManagerAdapter`

**Bean 주입 후 캐시 사용 예시:**

```java
import baas.infra.core.CacheManagerAdapter;
import org.springframework.stereotype.Service;

@Service
public class SampleCacheService {

    private final CacheManagerAdapter cacheManager;

    public SampleCacheService(CacheManagerAdapter cacheManager) {
        this.cacheManager = cacheManager;
    }

    public void cacheUserSession(String userId, String sessionData) {
        cacheManager.put("session:" + userId, sessionData, 600); // 600초 (10분)
    }

    public String getUserSession(String userId) {
        return cacheManager.get("session:" + userId, String.class);
    }

    public void deleteUserSession(String userId) {
        cacheManager.delete("session:" + userId);
    }
}
```

**(참고)** `put` 메서드는 초(`long`), 또는 `"10m"`, `"2h"` 형식 문자열도 지원합니다.

---

### 2. Kafka 이벤트 퍼블리시 - `EventPublisher`

**Bean 주입 후 이벤트 발행 예시:**

```java
import baas.infra.core.EventPublisher;
import org.springframework.stereotype.Service;

@Service
public class PaymentEventService {

    private final EventPublisher<Object> eventPublisher;

    public PaymentEventService(EventPublisher<Object> eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void publishPaymentCompletedEvent(String paymentId) {
        PaymentCompletedEvent event = new PaymentCompletedEvent(paymentId, "SUCCESS");
        eventPublisher.publish("payment.completed", event);
    }
}
```

※ `PaymentCompletedEvent`는 예시용 POJO입니다.

---

## 환경설정 주의사항

### _WARNING : 랜선 미연결시 192.168.0.151 workstation 서버는 접속불가합니다._

### Redis

- application.yml에 Redis 접속 설정이 필요합니다.

```yaml
spring:
  redis:
    host: 192.168.0.151
    port: 6379
```

### Kafka

- application.yml에 Kafka broker 정보가 필요합니다.

```yaml
spring:
  kafka:
    bootstrap-servers: http://192.168.0.151:29092,http://192.168.0.151:39092,http://192.168.0.151:49092
```

---

## 추가 계획

| 항목                              | 설명                               |
| :-------------------------------- | :--------------------------------- |
| Redis 분산락 기능 추가 예정       | `tryLock`, `unlock` 기능 제공      |
| Kafka 트랜잭션 퍼블리시 추가 예정 | Exactly Once 전송을 위한 옵션 강화 |

---

## 문의

- DM
