package baas.infra.kafka.config;

import baas.infra.kafka.exception.ConsumerErrorHandler;
import baas.infra.kafka.exception.DefaultConsumerErrorHandler;
import baas.infra.kafka.exception.DefaultProducerExceptionHandler;
import baas.infra.kafka.exception.ProducerExceptionHandler;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Kafka 관련 예외 처리 핸들러의 기본 구현체를 제공하고 Spring Bean으로 등록하는 설정 클래스입니다.
 *
 * <p>이 클래스는 Spring Boot의 자동 구성 원칙에 따라 동작합니다. 즉, 애플리케이션 개발자가
 * {@link ProducerExceptionHandler} 또는 {@link ConsumerErrorHandler} 인터페이스에 대한
 * 커스텀 구현체를 직접 빈으로 등록한 경우에는, 이 클래스에서 제공하는 기본 구현체 빈들이 등록되지 않습니다.
 * 이를 통해 개발자는 필요에 따라 infra 모듈의 기본 예외 처리 동작을 쉽게 재정의하거나 확장할 수 있습니다.</p>
 *
 * <p>등록되는 기본 핸들러는 다음과 같습니다:</p>
 * <ul>
 * <li>{@link DefaultProducerExceptionHandler}: Kafka 메시지 발행 실패 시 예외 정보를 로깅합니다.</li>
 * <li>{@link DefaultConsumerErrorHandler}: Kafka 메시지 소비 실패 시 (DLT가 비활성화된 경우 그리고 재시도가 모두 소진된 경우)
 * 예외 정보를 로깅하고, infra 모듈의 후속 조치(예: 메시지 폐기)가 계속 진행되도록 합니다.</li>
 * </ul>
 *
 * @see ProducerExceptionHandler
 * @see DefaultProducerExceptionHandler
 * @see ConsumerErrorHandler
 * @see DefaultConsumerErrorHandler
 * @see ConditionalOnMissingBean
 */
@Configuration
public class KafkaExceptionHandlersConfig {

    /**
     * Kafka 프로듀서에서 메시지 발행 중 예외가 발생했을 때 이를 처리하기 위한 기본 {@link ProducerExceptionHandler} 구현체를 Bean으로 등록합니다.
     *
     * <p>이 빈은 {@link ConditionalOnMissingBean} 어노테이션에 의해, 애플리케이션 컨텍스트 내에
     * 다른 {@link ProducerExceptionHandler} 타입의 빈이 이미 존재하지 않는 경우에만 등록됩니다.
     * 기본 구현체인 {@link DefaultProducerExceptionHandler}는 발행 실패 정보를 로그로 기록합니다.</p>
     *
     * @return {@link DefaultProducerExceptionHandler}의 새 인스턴스.
     */
    @Bean
    @ConditionalOnMissingBean(ProducerExceptionHandler.class) // 다른 ProducerExceptionHandler 빈이 없을 때만 생성
    public ProducerExceptionHandler producerExceptionHandler() {
        return new DefaultProducerExceptionHandler();
    }

    /**
     * Kafka 컨슈머에서 메시지 처리 중 예외가 발생했을 때 (DLT가 비활성화되고 기본 재시도가 모두 실패한 후)
     * 이를 처리하기 위한 기본 {@link ConsumerErrorHandler} 구현체를 Bean으로 등록합니다.
     *
     * <p>이 빈은 {@link ConditionalOnMissingBean} 어노테이션에 의해, 애플리케이션 컨텍스트 내에
     * 다른 {@link ConsumerErrorHandler} 타입의 빈이 이미 존재하지 않는 경우에만 등록됩니다.
     * 기본 구현체인 {@link DefaultConsumerErrorHandler}는 실패 컨텍스트 정보를 로그로 기록하고,
     * {@code false}를 반환하여 infra 모듈의 {@link org.springframework.kafka.listener.DefaultErrorHandler}가
     * 해당 메시지를 폐기하도록 유도합니다.</p>
     *
     * @return {@link DefaultConsumerErrorHandler}의 새 인스턴스.
     */
    @Bean
    @ConditionalOnMissingBean(ConsumerErrorHandler.class) // 다른 ConsumerErrorHandler 빈이 없을 때만 생성
    public ConsumerErrorHandler consumerErrorHandler() {
        return new DefaultConsumerErrorHandler();
    }
}