# 📦 Infra 모듈 사용 가이드

`infra` 모듈은 BaaS 프로젝트 전반에서 공통으로 사용하는 Redis·Kafka 래퍼 라이브러리입니다.  
멀티모듈 Spring Boot 환경에서 다음 한 줄만 추가하면 바로 활용 가능합니다:

```gradle
dependencies {
  implementation project(":infra")
}
````

---

## 🔍 주요 기능

| 기능                   | 인터페이스                            | 설명                                                 |
| -------------------- | -------------------------------- | -------------------------------------------------- |
| **Redis 캐시**         | `CacheManagerAdapter`            | TTL 기반 키/값 저장·조회·삭제                                |
| **일반 Kafka 이벤트 발행**  | `EventPublisher<T>`              | 토픽명 + 페이로드만으로 메시지 발행                               |
| **보상 트랜잭션 Kafka 발행** | `CompensatableEventPublisher<T>` | `sagaId`, `stepName`, `payload`, `timestamp` 포함 발행 |
| **Producer 에러 처리**   | `ProducerExceptionHandler`       | 발행 실패 시 로그·DLQ 전송 등 커스터마이징 가능                      |
| **Consumer 에러 처리**   | `ConsumerErrorHandler`           | 소비 실패 시 재시도·알림 등 커스터마이징 가능                         |

---

## ⚙️ 설정

### 1. Redis

```yaml
spring:
  redis:
    host: <REDIS_HOST>
    port: <REDIS_PORT>
```

### 2. Kafka

```yaml
infra:
  kafka:
    enabled: true
    bootstrap-servers:
      - <BROKER1>
      - <BROKER2>
    acks: all
    retries: 3
    batch-size: 16384
    linger-ms: 1
    group-id: <YOUR_GROUP_ID>
    auto-offset-reset: earliest
    # 필요 시 추가 옵션(custom map) 지정 가능
```

> **Tip:** `enable-transactions: true` + `transactional-timeout: 60s` 를 쓰면
> 트랜잭션 프로듀서 설정이 자동 적용됩니다.

---

## 🚀 시작하기

### 1. 애플리케이션 등록

```java
@SpringBootApplication
@EnableInfraKafka   // Kafka auto-config (선택)
public class MyApp {
  public static void main(String[] args) {
    SpringApplication.run(MyApp.class, args);
  }
}
```

* `@EnableInfraKafka` 없이도 `infra.kafka.enabled: true` 만으로 작동합니다.

### 2. Redis 캐시 사용

```java
@Service
public class SessionService {
  private final CacheManagerAdapter cache;

  public SessionService(CacheManagerAdapter cache) {
    this.cache = cache;
  }

  public void save(String key, Object value) {
    cache.put(key, value, "30m");       // “30m” 또는 초 단위(정수) 가능
  }

  public <T> T load(String key, Class<T> type) {
    return cache.get(key, type);
  }

  public void remove(String key) {
    cache.delete(key);
  }
}
```

### 3. Kafka 이벤트 발행

#### 3-1. 일반 이벤트

```java
@Service
public class OrderEventService {
  private final EventPublisher<OrderCreatedEvent> pub;

  public OrderEventService(EventPublisher<OrderCreatedEvent> pub) {
    this.pub = pub;
  }

  public void emit(String orderId) {
    pub.publish("order.created", new OrderCreatedEvent(orderId));
  }
}
```

#### 3-2. 보상 트랜잭션 이벤트

```java
@Service
public class SagaService {
  private final CompensatableEventPublisher<SagaPayload> sagaPub;

  public SagaService(CompensatableEventPublisher<SagaPayload> sagaPub) {
    this.sagaPub = sagaPub;
  }

  public void start(String sagaId, SagaPayload payload) {
    sagaPub.publish("order.saga", sagaId, "step1", payload);
  }
}
```

---

## 🛠️ 에러 처리 커스터마이징

### Producer

```java
@Component
public class CustomProducerHandler implements ProducerExceptionHandler {
  @Override
  public void handlePublishError(String topic, Object payload, Throwable ex) {
    // 예: Sentry 보고, DLQ 전송 등
  }
}
```

### Consumer

```java
@Component
public class CustomConsumerHandler implements ConsumerErrorHandler {
  @Override
  public void handleError(String topic, Object payload, Exception ex) {
    // 예: 알림·재처리 로직 구현
  }
}
```

---

## ✅ 요약

1. **의존성 추가**: `implementation project(":infra")`
2. **설정**: `application.yml` 에 Redis/Kafka 프로퍼티 작성
3. **등록**: (선택) `@EnableInfraKafka`
4. **사용**: `CacheManagerAdapter`, `EventPublisher<T>`, `CompensatableEventPublisher<T>` 주입
5. **커스터마이징**: `ProducerExceptionHandler`, `ConsumerErrorHandler` 구현

위 다섯 단계로 Redis·Kafka 인프라를 단 몇 분 만에 통합하고, **추상화된 API** 로 생산성을 극대화하세요! 🚀
