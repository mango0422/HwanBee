# HwanBee Infra Module 사용 설명서

## 📚 개요

**HwanBee 프로젝트의 `infra` 모듈**은
Kafka 기반 메시징 처리와 Redis 캐시 관리 등,
*전사적으로 재사용되는 핵심 인프라 기능*을 제공합니다.
비즈니스 로직과 인프라 기술을 분리하여
**유연하고 확장 가능한 시스템** 구축을 목표로 합니다.

---

## ✨ 주요 기능

* **Kafka 메시징**

    * 일반 이벤트/보상(Compensation) 이벤트 발행
    * 유연한 프로듀서/컨슈머 설정 (타임아웃, 재시도, DLT, 보안 등)
    * 토픽 자동 생성 및 관리 (설정 기반)
    * 예외/오류 컨텍스트 제공

* **Redis 캐시**

    * 분산 캐시용 `CacheManagerAdapter` 구현체 제공
    * 다양한 타입 데이터 저장/조회 (JSON 직렬화 기반)
    * 캐시별 만료시간 지정 (기본값 및 개별 설정 지원)

* **핵심 추상화**

    * 인프라 기술 변화에 서비스 코드 영향 최소화를 위한 추상 인터페이스 제공

        * `CacheManagerAdapter`
        * `EventPublisher`
        * `CompensatableEventPublisher`

---

## 🛠️ 동작 원리 및 사용법

### 1. 핵심 추상화 (`baas.infra.core`)

* **CacheManagerAdapter**

    * 캐시 저장/조회/삭제 API 제공
    * ex) `put(key, value, timeoutSeconds)`, `get(key, clazz)`, `delete(key)`

* **EventPublisher<T>**

    * Kafka 등으로 일반 이벤트 발행
    * ex) `publish(topic, message)`

* **CompensatableEventPublisher<T>**

    * 사가(Saga) 패턴 등 보상 트랜잭션용 이벤트 발행
    * ex) `publish(topic, sagaId, stepName, payload)`

### 2. Kafka 통합 (`baas.infra.kafka`)

#### 2-1. 설정 (`application.yml`/`.properties`)

* **공통 옵션**

    * `infra.kafka.bootstrap-servers`: Kafka 브로커 목록
    * `acks`, `retries`, `batch-size`, `linger-ms`: Producer 주요 옵션
    * `group-id`, `auto-offset-reset`: Consumer 주요 옵션
    * `consumer-concurrency`: 컨슈머 동시성
    * `enable-transactions`, `transactional-timeout`
    * `producer.*`, `consumer.*`: Kafka 클라이언트 세부 옵션
    * `dlt.enabled` 등 DLT(Dead Letter Topic) 관련 설정
    * `not-retryable-exceptions`: 재시도 불가 예외 설정
    * `consumer-trusted-packages`: 역직렬화 허용 패키지

* **토픽 관리**

    * `infra.kafka.enable-topic-auto-create: true` (토픽 자동 생성)
    * `infra.kafka.admin.topics` 아래 토픽명/파티션/복제계수 등 정의

      ```yaml
      infra:
        kafka:
          enable-topic-auto-create: true
          admin:
            topics:
              - name: "order-service-topic"
                partitions: 3
                replicationFactor: 3
      ```

#### 2-2. 이벤트 발행 및 수신

* **발행**

  ```java
  @Service
  public class MyService {
      private final EventPublisher<MyEventPayload> eventPublisher;
      private final CompensatableEventPublisher<MySagaPayload> compensatableEventPublisher;
      // ...
      public void processSomething() {
          eventPublisher.publish("some-topic", payload);
      }
      public void startSaga() {
          compensatableEventPublisher.publish("saga-topic", "uniqueSagaId", "step1Action", sagaPayload);
      }
  }
  ```

    * 발행 성공/실패시 로깅, 예외처리는 `ProducerExceptionHandler`(기본: `DefaultProducerExceptionHandler`)를 통해 처리

* **수신**

  ```java
  @Component
  public class MyKafkaListeners {
      @KafkaListener(topics = "some-topic", groupId = "my-group")
      public void listenToSomeTopic(MyEventPayload payload, ConsumerRecord<String, MyEventPayload> record) {
          // 메시지 처리
      }
  }
  ```

* **오류처리**

    * DLT 사용 여부(`infra.kafka.dlt.enabled`)에 따라 `DefaultErrorHandler` 설정

        * **DLT 활성:** `DeadLetterPublishingRecoverer` 사용, 지정 횟수 재시도 후 DLT로 전송
        * **DLT 비활성:** `ConsumerErrorHandler` 등으로 재시도 및 폐기 처리
        * 재시도 불가 예외 발생 시 즉시 DLT/폐기



#### 2-3. 자동 구성 빈

* `ProducerFactory<String, Object>`, `KafkaTemplate<String, Object>`
* `ConsumerFactory<String, Object>`, `ConcurrentKafkaListenerContainerFactory<String, Object>`
* `ProducerExceptionHandler`, `ConsumerErrorHandler`
* `List<NewTopic>` (토픽 자동 생성)

---

## 1️⃣ **에러 처리 커스터마이징/확장 안내 — 적절한 위치**

**추천 위치:**
**2-2. 이벤트 발행 및 수신** *이후*
(즉, Kafka 발행/수신/오류처리 설명 직후, 자동 구성 빈 설명 전)

**이유:**
Kafka 메시징에서 가장 많이 확장되는 기능이 예외처리(핸들러)이며,
서비스 개발자가 가장 혼란스러워 하는 영역이기도 함.
Kafka 사용법, 오류처리 기본 설명 뒤에,
“커스텀 에러 처리 및 확장”을 명확히 별도 강조하는 것이 직관적입니다.

---

## 2️⃣ **추가될 내용 (형식에 맞게)**

---

### 🛡️ 에러 처리 커스터마이징/확장 가이드

infra 모듈은 Kafka/Redis와 연동되는 에러 처리 로직의 기본 구현체를 제공합니다.
개별 서비스(모듈) 요구에 따라 \*\*에러 처리 로직(핸들러)\*\*를 **자유롭게 확장/교체**할 수 있습니다.

#### **ProducerExceptionHandler / ConsumerErrorHandler 확장 방법**

* **기본 동작**

    * Kafka 메시지 발행 실패: `ProducerExceptionHandler`(기본: `DefaultProducerExceptionHandler`)
    * Kafka 메시지 수신(Listener) 실패: `ConsumerErrorHandler`(기본: `DefaultConsumerErrorHandler`)
    * 각 핸들러는 자동으로 빈으로 주입 및 적용

* **커스터마이징 방법**

    1. **내 서비스/모듈에 맞는 구현체를 생성**

       ```java
       @Component
       public class MyCustomConsumerErrorHandler implements ConsumerErrorHandler {
           @Override
           public boolean handleError(ErrorContext ctx) {
               // 서비스별 고유 에러 코드, 로깅, 장애 알림, 후처리 로직 구현
               log.error("Custom error for my module: " + ctx);
               notifyDevOps(ctx); // (예: 슬랙/메일 등 연동)
               return false; // false면 infra가 폐기, true면 추가 처리 없이 종료
           }
       }
       ```
    2. **Bean으로 등록만 하면 infra가 자동 적용**

        * 별도의 설정/등록 필요 없이 Spring 빈만 등록하면 해당 구현체가 우선 적용됩니다.
    3. **ProducerExceptionHandler도 동일 방식으로 커스텀 가능**

* **실무 팁**

    * 서비스별로 **에러코드 Enum/유형**을 정의하여
      핸들러에서 장애 유형별로 운영 알림, 재처리, 통계, 보상 트리거 등도 자유롭게 구현 가능
    * DLT로 이동된 메시지에 대한 **운영팀 모니터링/수동 재처리 도구 연동도 용이**

> **즉, 개발자는 infra의 표준 기능을 그대로 사용하거나,
> 필요시 자신의 서비스 요구에 맞는 커스텀 핸들러만 구현/등록하면
> 복잡한 예외처리/운영알림/보상로직도 유연하게 확장할 수 있습니다.**

---

### 3. Redis 통합 (`baas.infra.redis`)

#### 3-1. 설정

* **Spring Boot 기본 Redis 설정**

    * `spring.data.redis.host`, `spring.data.redis.port` 등
* **infra 추가 옵션**

    * `infra.redis.default-cache-timeout-seconds`: 캐시 기본 만료(초), default=300

#### 3-2. 사용

* `CacheManagerAdapter`를 주입받아 사용

  ```java
  @Service
  public class ProductService {
      private final CacheManagerAdapter cacheManager;
      public Product getProductById(String productId) {
          Product product = cacheManager.get(productId, Product.class);
          if (product != null) return product;
          // DB 조회 등 후
          cacheManager.put(productId, product, "10m");
          return product;
      }
  }
  ```
* **RedisTemplate**은 키에 `StringRedisSerializer`, 값에 `GenericJackson2JsonRedisSerializer` 적용
  (주입된 ObjectMapper 사용, JSON 직렬화)

---



---

## 📦 주요 의존 라이브러리

* **Spring Kafka**

    * KafkaTemplate, @KafkaListener, KafkaAdmin, NewTopic, DefaultErrorHandler 등
* **Spring Data Redis**

    * RedisTemplate, RedisConnectionFactory
* **Jackson Databind**

    * ObjectMapper (직렬화/역직렬화)
* **Spring Boot Configuration Processor**

    * @ConfigurationProperties 기반 메타데이터 생성

**정확한 버전 및 전체 의존성:**
`build.gradle` 파일의 dependencies 블록 참고

---

## ⚙️ 빌드 및 Javadoc

* **JAR 빌드:**
  `./gradlew :infra:jar`
* **Javadoc 생성:**
  `./gradlew :infra:javadocJar` (UTF-8 인코딩)
* **패키지 개요:**
  `infra/src/main/resources/overview.html`에 작성

---

### 참고

* [Spring Kafka 공식 문서](https://docs.spring.io/spring-kafka/)
* [Spring Data Redis 공식 문서](https://docs.spring.io/spring-data/redis/docs/current/reference/html/)
* [Jackson 공식 문서](https://github.com/FasterXML/jackson)

---

> **문의/피드백:**
> 본 문서는 HwanBee infra 모듈의 활용에 필요한 핵심만을 정리하였으며,
> 상세 구현이나 확장 방법은 실제 소스 코드와 함께 참고하길 권장합니다.
> (구체적인 사용 예제, 설계 변경 문의는 별도 이슈로 남겨주세요.)
