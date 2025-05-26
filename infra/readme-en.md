# HwanBee Infra Module Developer Guide

## 1. Introduction

The HwanBee `infra` module provides foundational infrastructure components for the HwanBee project. It aims to abstract and simplify interactions with common services like Apache Kafka for messaging and Redis for caching. This module offers pre-configured beans and sensible defaults, while also allowing for customization through application properties.

**Key Features:**

* **Core Abstractions:** Defines common interfaces (`CacheManagerAdapter`, `EventPublisher`, `CompensatableEventPublisher`) for loose coupling.
* **Kafka Integration:**
    * Simplified producer and consumer configuration.
    * Easy-to-use event publishing for regular and compensatable (Saga-pattern) events.
    * Robust error handling, including Dead Letter Topic (DLT) support and non-retryable exception management.
    * Auto-configuration of Kafka components.
* **Redis Cache Integration:**
    * An adapter for common caching operations (`put`, `get`, `delete`).
    * JSON serialization for cached objects.
    * Flexible timeout configurations.
    * Auto-configuration of Redis components.
* **Validation:** Includes `spring-boot-starter-validation` for bean validation.

This guide will walk you through setting up and using the functionalities provided by the `infra` module.

## 2. Prerequisites

Before using the `infra` module, ensure you have:

1.  **Running Kafka Instance:** Required if you plan to use Kafka-related features.
2.  **Running Redis Instance:** Required if you plan to use Redis caching features.
3.  **Spring Boot Application:** This module is designed to be integrated into a Spring Boot application.

## 3. Core Abstractions (`baas.infra.core`)

These interfaces define the contracts for common infrastructure operations. Implementations are provided for Kafka and Redis, but you could provide your own if needed.

* **`CacheManagerAdapter`**:
    * Defines an adapter for cache management functionalities.
    * Provides abstraction over specific cache implementations (e.g., Redis, Ehcache).
    * Methods:
        * `<T> void put(String key, T value, long timeoutSeconds)`: Stores data with a timeout in seconds.
        * `<T> T get(String key, Class<T> clazz)`: Retrieves data.
        * `void delete(String key)`: Deletes data.

* **`EventPublisher<T>`**:
    * Interface for publishing generic events asynchronously via a message broker (e.g., Kafka).
    * Methods:
        * `void publish(String topic, T message)`: Publishes a message to a topic.

* **`CompensatableEventPublisher<T>`**:
    * Interface for publishing events that require compensation logic, typically used in Saga patterns.
    * Methods:
        * `void publish(String topic, String sagaId, String stepName, T payload)`: Publishes a compensatable event.

## 4. Kafka Integration (`baas.infra.kafka`)

The Kafka integration provides robust and configurable messaging capabilities.

### 4.1. Enabling Kafka Features

To enable Kafka features provided by this module, add the `@EnableInfraKafka` annotation to one of your Spring `@Configuration` classes:

```java
import baas.infra.kafka.EnableInfraKafka;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableInfraKafka
public class AppConfig {
    // ... your other configurations
}
```

This annotation imports necessary Kafka configuration classes:
 * KafkaClusterProperties: For cluster and client properties.
 * KafkaProducerConfig: For producer setup.
 * KafkaConsumerConfig: For consumer setup.
 * KafkaExceptionHandlersConfig: For default exception handlers.
The Kafka integration can be disabled entirely by setting infra.kafka.enabled=false in your application.properties or application.yml.
4.2. Configuration (KafkaClusterProperties)
All Kafka-related configurations are centralized in KafkaClusterProperties and can be set via your application.yml (or .properties) file under the infra.kafka prefix.
Key Configuration Properties:
```yaml
infra:
  kafka:
    enabled: true # (Default: true) Set to false to disable all Kafka features
    bootstrap-servers: "localhost:9092" # Comma-separated list of Kafka brokers
    # Producer common settings
    acks: "all" # (Default: "all")
    retries: 3
    batch-size: 16384 # bytes
    linger-ms: 1
    producer-client-id-prefix: "my-app-producer" # (Default: "infra-producer")
    producer-delivery-timeout: "120s" # (Default: 120s)
    producer-request-timeout: "30s" # (Default: 30s)
    compression-type: "snappy" # (Default: "snappy") none, gzip, snappy, lz4, zstd
    enable-transactions: false # (Default: false)
    transactional-timeout: "60s" # (Default: 60s)

    # Consumer common settings
    group-id: "my-consumer-group" # (Default: "infra-default-group")
    auto-offset-reset: "earliest" # (Default: "earliest") latest, none
    consumer-concurrency: 1 # (Default: 1) Number of consumer threads per listener
    consumer-client-id-prefix: "my-app-consumer" # (Default: "infra-consumer")
    enable-auto-commit: false # (Default: false) Recommended to keep false and use manual ack
    session-timeout: "45s" # (Default: 45s)
    heartbeat-interval: "10s" # (Default: 10s)
    max-poll-interval: "5m" # (Default: 5m)
    max-poll-records: 500 # (Default: 500)
    fetch-min-bytes: 1 # (Default: 1)
    fetch-max-wait: "500ms" # (Default: 500ms)
    isolation-level: "read_uncommitted" # (Default: "read_uncommitted") Set to "read_committed" if producer transactions are enabled.

    # DLT (Dead Letter Topic) settings
    dlt:
      enabled: true # (Default: false)
      topic-suffix: ".DLT" # (Default: ".DLT") Original topic + suffix = DLT name
      num-partitions: 1
      replication-factor: 1
      retry-attempts: 3 # Total attempts (1 initial + 2 retries) before sending to DLT
      retry-interval-ms: 1000 # 1 second

    # Retry settings when DLT is disabled
    retry-disabled:
      attempts: 2 # Total attempts (1 initial + 1 retry) if DLT is off
      interval-ms: 1000

    # List of FQCNs for exceptions that should not be retried
    not-retryable-exceptions:
      - "baas.myproject.exception.MyBusinessValidationException"
      - "org.springframework.messaging.converter.MessageConversionException"

    # Additional custom Kafka producer/consumer properties
    producer:
      # "max.in.flight.requests.per.connection": "1" # Example for transactional producers
      # any.other.producer.property: value
    consumer:
      # "security.protocol": "SASL_SSL"
      # any.other.consumer.property: value
```

Refer to KafkaClusterProperties.java Javadoc for a full list and detailed explanation of all properties.
Note on Serialization:
 * Producers: Keys are serialized using StringSerializer. Values are serialized using JsonSerializer (from Spring Kafka).
 * Consumers: Keys are deserialized using StringDeserializer. Values are deserialized using JsonDeserializer.
   * JsonDeserializer.TRUSTED_PACKAGES is configured to include baas.infra.kafka.model,java.util,java.lang,java.time,*. The * allows deserialization of classes from your application packages.
   * JsonDeserializer.USE_TYPE_INFO_HEADERS is false. Type information is typically inferred from the @KafkaListener method signature.
4.3. Publishing Events
This module provides beans for EventPublisher and CompensatableEventPublisher. You can inject them into your services.

4.3.1. Standard Events (EventPublisher)
Inject EventPublisher<YourPayloadType> and use the publish method.

```java
import baas.infra.core.EventPublisher;
import org.springframework.stereotype.Service;
@Service
public class MyEventService {

    private final EventPublisher<MyCustomEventPayload> eventPublisher;

    public MyEventService(EventPublisher<MyCustomEventPayload> eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void sendNotification(String userId, String message) {
        MyCustomEventPayload payload = new MyCustomEventPayload(userId, message);
        eventPublisher.publish("notifications-topic", payload);
        // Publishing is asynchronous. Success/failure is logged by the infra module.
    }
}

// Example payload class
class MyCustomEventPayload {
    public String userId;
    public String content;

    public MyCustomEventPayload(String userId, String content) {
        this.userId = userId;
        this.content = content;
    }
    // Getters, setters, toString (or use a record)
}
```
The `KafkaTemplate<String, Object>` is generally used, meaning your MyCustomEventPayload will be serialized to JSON.
4.3.2. Compensatable Events (CompensatableEventPublisher)
Used for Saga patterns. The payload is wrapped in a CompensatableEvent object which includes sagaId, stepName, and timestamp.

```java
import baas.infra.core.CompensatableEventPublisher;
import org.springframework.stereotype.Service;

@Service
public class OrderSagaService {

    // The payload type here is Object to allow various compensatable event types
    private final CompensatableEventPublisher<Object> compensatableEventPublisher;

    public OrderSagaService(CompensatableEventPublisher<Object> compensatableEventPublisher) {
        this.compensatableEventPublisher = compensatableEventPublisher;
    }

    public void initiateOrderPlacement(String sagaId, OrderDetails orderDetails) {
        // ... some logic ...
        // Publish an event for the next step or a compensation event
        compensatableEventPublisher.publish(
            "order-compensation-topic",
            sagaId,
            "reserve-inventory-failed", // Or "inventory-reserved-successfully"
            orderDetails
        );
    }
}

// Example payload class
class OrderDetails {
    public String orderId;
    public String productId;
    public int quantity;
    // Getters, setters, toString
}
```

The `KafkaCompensatableEventPublisher` internally uses `KafkaTemplate<String, Object>` and sends a `baas.infra.kafka.model.CompensatableEvent<YourPayloadType>` object.

4.4. Consuming Events
Use the standard Spring Kafka @KafkaListener annotation. The ConcurrentKafkaListenerContainerFactory is automatically configured by the infra module based on your KafkaClusterProperties.

```java
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class NotificationConsumer {

    @KafkaListener(topics = "notifications-topic", groupId = "notification-consumers") // groupId here overrides infra.kafka.group-id if needed for specific listener
    public void handleNotification(@Payload MyCustomEventPayload payload, Acknowledgment ack) {
        System.out.println("Received notification: User ID: " + payload.userId + ", Message: " + payload.content);
        // Process the payload
        // ...

        // Manually acknowledge if infra.kafka.enable-auto-commit is false (recommended)
        ack.acknowledge();
    }

    @KafkaListener(topics = "order-compensation-topic", groupId = "order-compensators")
    public void handleOrderCompensation(baas.infra.kafka.model.CompensatableEvent<OrderDetails> event, Acknowledgment ack) {
        System.out.println("Received compensatable event: Saga ID: " + event.sagaId());
        System.out.println("Step Name: " + event.stepName());
        OrderDetails payload = event.payload();
        System.out.println("Order ID: " + payload.orderId);

        // Implement compensation logic based on event.stepName() and payload
        // ...

        ack.acknowledge();
    }
}
```

4.5. Kafka Error Handling
The infra module provides sophisticated error handling for consumers.
4.5.1. Non-Retryable Exceptions
Some exceptions indicate a fundamental problem with the message (e.g., deserialization failure, validation error) and should not be retried.
 * Predefined: NonRetryableErrorType enum lists common non-retryable exceptions like SerializationException, ConstraintViolationException, IllegalStateException, IllegalArgumentException.
 * Custom: You can add your application-specific FQCNs to infra.kafka.not-retryable-exceptions in your YAML configuration.
When a non-retryable exception occurs, retries are skipped, and the message goes directly to DLT (if enabled) or is handled by the ConsumerErrorHandler.
4.5.2. Retry and DLT (Dead Letter Topic)
 * If DLT is enabled (infra.kafka.dlt.enabled: true):
   * Messages causing retryable exceptions will be retried based on dlt.retry-attempts and dlt.retry-interval-ms.
   * If retries are exhausted, the message is sent to a DLT. The DLT name is originalTopicName + dlt.topic-suffix.
 * If DLT is disabled (infra.kafka.dlt.enabled: false):
   * Messages causing retryable exceptions will be retried based on retry-disabled.attempts and retry-disabled.interval-ms.
   * If retries are exhausted, the configured ConsumerErrorHandler is invoked.
4.5.3. Customizing Consumer Error Handling (ConsumerErrorHandler)
If DLT is disabled and retries are exhausted, or if a non-retryable error occurs and DLT is disabled, the ConsumerErrorHandler bean is invoked.
You can provide your own implementation:

```java
import baas.infra.kafka.error.ErrorContext;
import baas.infra.kafka.exception.ConsumerErrorHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component // This will override the DefaultConsumerErrorHandler
public class MyCustomConsumerErrorHandler implements ConsumerErrorHandler {
    private static final Logger log = LoggerFactory.getLogger(MyCustomConsumerErrorHandler.class);

    @Override
    public boolean handleError(ErrorContext ctx) {
        log.error("Custom handling of Kafka consumer error. Topic: {}, Partition: {}, Offset: {}, Exception: {}",
                ctx.topic(), ctx.partition(), ctx.offset(), ctx.cause().getMessage());
        // Add custom logic: e.g., send to an alert system, store in a database for manual review

        // return true:  If you have fully handled/consumed the error and no further action (like discarding) is needed from infra.
        // return false: If infra should proceed with its default logic (typically discarding the message after logging).
        // The DefaultConsumerErrorHandler returns false.
        return true; // Example: We've handled it, don't discard.
    }
}
```

The ErrorContext object provides details about the error, including the original record, the exception, and a mapped NonRetryableErrorType if applicable.
4.5.4. Customizing Producer Exception Handling (ProducerExceptionHandler)
By default, DefaultProducerExceptionHandler logs errors. You can provide a custom bean to override this:

```java
import baas.infra.kafka.exception.ProducerExceptionHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component // This will override the DefaultProducerExceptionHandler
public class MyCustomProducerExceptionHandler implements ProducerExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(MyCustomProducerExceptionHandler.class);

    @Override
    public void handlePublishError(String topic, Object payload, Throwable ex) {
        log.error("ALERT! Kafka publish failed for topic {}: Payload: {}. Error: {}", topic, payload, ex.getMessage(), ex);
        // Add custom logic: e.g., notify monitoring system
    }
}
```

5. Redis Cache Integration (baas.infra.redis)
Provides an implementation of CacheManagerAdapter using Redis.
5.1. Configuration (RedisConfig)
Redis components are auto-configured if spring-boot-starter-data-redis is on the classpath. The infra module provides a RedisCacheManager bean.
You can configure the default cache timeout:

```yaml
infra:
  redis:
    default-cache-timeout-seconds: 300 # (Default: 300 seconds = 5 minutes)

# Standard Spring Boot Redis properties
spring:
  data:
    redis:
      host: localhost
      port: 6379
      # password: your-password
      # timeout: 60000ms
      # jedis:
      #   pool:
      #     max-active: 8
      #     max-idle: 8
      #     min-idle: 0
      # lettuce:
      #   pool:
      #     max-active: 8
      #     max-idle: 8
      #     min-idle: 0
```

Serialization:
The RedisTemplate<String, Object> is configured with:
 * Key Serializer: `StringRedisSerializer`
 * Value Serializer: `GenericJackson2JsonRedisSerializer` (objects are stored as JSON)
 * Hash Key Serializer: `StringRedisSerializer`
 * Hash Value Serializer: `GenericJackson2JsonRedisSerializer`

5.2. Using the Cache (CacheManagerAdapter)
Inject the CacheManagerAdapter (which will be the RedisCacheManager instance) into your services.

```java
import baas.infra.core.CacheManagerAdapter;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private final CacheManagerAdapter cacheManager;

    public ProductService(CacheManagerAdapter cacheManager) {
        this.cacheManager = cacheManager;
    }

    public Product getProductById(String productId) {
        String cacheKey = "product::" + productId;
        Product product = cacheManager.get(cacheKey, Product.class);

        if (product == null) {
            product = fetchProductFromDatabase(productId); // Your actual data fetching logic
            if (product != null) {
                // Store in cache with default timeout (from infra.redis.default-cache-timeout-seconds)
                cacheManager.put(cacheKey, product, 0); // timeoutSeconds <= 0 uses default

                // Or store with a specific timeout in seconds
                // cacheManager.put(cacheKey, product, 3600); // 1 hour

                // Or store with a specific timeout using duration string (RedisCacheManager specific)
                // if (cacheManager instanceof baas.infra.redis.RedisCacheManager) {
                // ((baas.infra.redis.RedisCacheManager) cacheManager).put(cacheKey, product, "1h");
                // ((baas.infra.redis.RedisCacheManager) cacheManager).put(cacheKey, product, "30m");
                // ((baas.infra.redis.RedisCacheManager) cacheManager).put(cacheKey, product, "90s");
                // }
            }
        }
        return product;
    }

    public void evictProductCache(String productId) {
        String cacheKey = "product::" + productId;
        cacheManager.delete(cacheKey);
    }

    private Product fetchProductFromDatabase(String productId) {
        // Simulate DB call
        if ("P123".equals(productId)) {
            return new Product(productId, "Awesome Gadget", 99.99);
        }
        return null;
    }
}

// Example Product class
class Product {
    public String id;
    public String name;
    public double price;

    // Default constructor for Jackson deserialization
    public Product() {}

    public Product(String id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }
    // Getters, setters, toString
}
```

The RedisCacheManager offers an overloaded put method that accepts a duration string (e.g., "30s", "5m", "1h"). If you need to use this specific feature, you can cast the CacheManagerAdapter to RedisCacheManager or inject RedisCacheManager directly.
6. Validation
The org.springframework.boot:spring-boot-starter-validation dependency is included. This allows you to use JSR 380 (Bean Validation) annotations (e.g., @Valid, @NotNull, @Size) in your DTOs and service method parameters.
Example (used with Kafka consumers):
If a consumed message (payload) is a DTO annotated with validation constraints, and the listener method parameter is annotated with @Valid, Spring will automatically validate it. A ConstraintViolationException will be thrown if validation fails, which is typically treated as a non-retryable error by the Kafka error handling mechanism.
7. Building and Javadoc
The build.gradle file is configured to:
 * Build a JAR for the infra module.
 * Generate a Javadoc JAR (infra-version-javadoc.jar).
 * The Javadoc uses UTF-8 encoding and includes an overview.html for a package summary.
To build:
`./gradlew build`

Generated Javadoc can be found in build/docs/javadoc. The Javadoc JAR will be in build/libs.
This guide should provide a solid understanding of the infra module's capabilities. For more detailed information on specific configurations or advanced use cases, please refer to the Javadoc comments within the source code of the respective classes.

