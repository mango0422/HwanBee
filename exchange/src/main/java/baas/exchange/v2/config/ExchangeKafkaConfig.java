// exchange/src/main/java/baas/exchange/v2/config/ExchangeKafkaConfig.java
package baas.exchange.v2.config;

import baas.exchange.v2.dto.ExchangeEvent;
import baas.infra.kafka.KafkaClusterProperties;
import baas.infra.kafka.error.ErrorContext;
import baas.infra.kafka.error.NonRetryableErrorType;
import baas.infra.kafka.exception.ConsumerErrorHandler;
import baas.infra.kafka.exception.DefaultConsumerErrorHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.ConsumerRecordRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.transaction.KafkaTransactionManager;
import org.springframework.util.backoff.BackOff;
import org.springframework.util.backoff.FixedBackOff;

import java.util.*;

@Configuration
public class ExchangeKafkaConfig {

    private static final Logger log = LoggerFactory.getLogger(ExchangeKafkaConfig.class);

    private final KafkaClusterProperties props;
    private final ObjectMapper objectMapper;

    public ExchangeKafkaConfig(KafkaClusterProperties props,
                               ObjectMapper objectMapper) {
        this.props = props;
        this.objectMapper = objectMapper;
    }

    /**
     * ExchangeEvent 전용 ConsumerFactory: JSON → ExchangeEvent 역직렬화
     */
    @Bean
    public ConsumerFactory<String, ExchangeEvent> exchangeEventConsumerFactory() {
        Map<String, Object> cfg = props.buildConsumerConfigs();

        JsonDeserializer<ExchangeEvent> deserializer =
                new JsonDeserializer<>(ExchangeEvent.class, objectMapper, false);

        // 반드시 dto 패키지를 신뢰 패키지(trusted package)로 추가해야 역직렬화가 가능합니다.
        deserializer.addTrustedPackages("baas.exchange.v2.dto");

        return new DefaultKafkaConsumerFactory<>(
                cfg,
                new StringDeserializer(),
                deserializer
        );
    }

    @Bean
    public KafkaTransactionManager<String,Object> kafkaTransactionManager(
            KafkaTemplate<String,Object> kafkaTemplate
    ) {
        // 스프링 부트가 만들어 둔 KafkaTemplate 의 ProducerFactory를 그대로 사용
        return new KafkaTransactionManager<>(kafkaTemplate.getProducerFactory());
    }

    /**
     * ExchangeEvent 전용 ListenerContainerFactory
     * - 트랜잭션 매니저를 수동 설정하지 않아도,
     *   spring.kafka.producer.transaction-id-prefix를 켜 두면,
     *   프로듀서/컨슈머 모두 트랜잭션 컨텍스트를 자동으로 관리합니다.
     */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, ExchangeEvent>
    kafkaJsonListenerContainerFactory(
            ConsumerFactory<String, ExchangeEvent> exConsumerFactory,
            ObjectProvider<ConsumerErrorHandler> handlerProvider
    ) {
        var factory = new ConcurrentKafkaListenerContainerFactory<String, ExchangeEvent>();
        factory.setConsumerFactory(exConsumerFactory);

        if (props.getConsumerConcurrency() > 0) {
            factory.setConcurrency(props.getConsumerConcurrency());
        }

        // ── DefaultErrorHandler(DLT / 비-DLT 재시도) 적용 ──
        DefaultConsumerErrorHandler defaultHandler =
                (DefaultConsumerErrorHandler) handlerProvider.getIfAvailable(DefaultConsumerErrorHandler::new);

        Set<Class<? extends Exception>> notRetryables = new HashSet<>();
        for (NonRetryableErrorType t : NonRetryableErrorType.values()) {
            Class<? extends Exception> c = t.getExceptionClass();
            if (Exception.class.isAssignableFrom(c)) {
                notRetryables.add(c);
            }
        }
        for (String fqn : props.getNotRetryableExceptions()) {
            try {
                Class<?> c = Class.forName(fqn);
                if (Exception.class.isAssignableFrom(c)) {
                    @SuppressWarnings("unchecked")
                    Class<? extends Exception> exClass = (Class<? extends Exception>) c;
                    notRetryables.add(exClass);
                }
            } catch (ClassNotFoundException ignored) {
                log.warn("Invalid not-retryable-exception class: {}", fqn);
            }
        }

        var retryCfg = props.getRetryDisabled();
        BackOff backOff = (retryCfg.getAttempts() > 0)
                ? new FixedBackOff(retryCfg.getIntervalMs(), retryCfg.getAttempts() - 1)
                : null;

        ConsumerRecordRecoverer recoverer = (record, ex) -> {
            ErrorContext ctx = ErrorContext.from(record, ex);
            boolean consumed = defaultHandler.handleError(ctx);
            if (!consumed) {
                log.warn("Record discarded after handler returned false. " +
                                "Topic={}, Partition={}, Offset={}, Exception={}",
                        ctx.topic(), ctx.partition(), ctx.offset(), ex.getClass().getSimpleName());
            }
        };

        DefaultErrorHandler errorHandler = (backOff != null)
                ? new DefaultErrorHandler(recoverer, backOff)
                : new DefaultErrorHandler(recoverer);

        if (!notRetryables.isEmpty()) {
            @SuppressWarnings("unchecked")
            Class<? extends Exception>[] array = notRetryables.toArray(new Class[0]);
            errorHandler.addNotRetryableExceptions(array);
        }

        factory.setCommonErrorHandler(errorHandler);
        log.info("Registered ExchangeEvent JSON consumer factory with concurrency={}",
                props.getConsumerConcurrency());

        return factory;
    }
}
