package baas.infra.kafka;

import baas.infra.kafka.exception.ConsumerErrorHandler;
import baas.infra.kafka.exception.DefaultConsumerErrorHandler;
import baas.infra.kafka.exception.DefaultProducerExceptionHandler;
import baas.infra.kafka.exception.ProducerExceptionHandler;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Kafka 관련 예외 처리 핸들러의 기본 구현체를 제공하는 설정 클래스입니다.
 *
 * <p>사용자가 {@link ProducerExceptionHandler} 또는 {@link ConsumerErrorHandler}의 커스텀 구현을 제공하지 않은 경우에만
 * 기본 구현체를 빈으로 등록합니다. 이는 Spring Boot의 자동 구성 원칙에 따라 동작하며,
 * 사용자가 명시적으로 대체 빈을 등록하면 해당 기본 구현체는 등록되지 않습니다.
 */
@Configuration
public class KafkaExceptionHandlersConfig {

    /**
     * Kafka 프로듀서 예외 처리기 기본 구현체를 Bean으로 등록합니다.
     *
     * <p>{@link ProducerExceptionHandler} 타입의 Bean이 이미 존재하지 않는 경우에만 등록됩니다.
     *
     * @return {@link DefaultProducerExceptionHandler} 인스턴스
     */
    @Bean
    @ConditionalOnMissingBean(ProducerExceptionHandler.class)
    public ProducerExceptionHandler producerExceptionHandler() {
        return new DefaultProducerExceptionHandler();
    }

    /**
     * Kafka 컨슈머 예외 처리기 기본 구현체를 Bean으로 등록합니다.
     *
     * <p>{@link ConsumerErrorHandler} 타입의 Bean이 이미 존재하지 않는 경우에만 등록됩니다.
     *
     * @return {@link DefaultConsumerErrorHandler} 인스턴스
     */
    @Bean
    @ConditionalOnMissingBean(ConsumerErrorHandler.class)
    public ConsumerErrorHandler consumerErrorHandler() {
        return new DefaultConsumerErrorHandler();
    }
}