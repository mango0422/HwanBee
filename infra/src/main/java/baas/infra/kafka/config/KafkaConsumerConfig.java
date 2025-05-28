package baas.infra.kafka.config;

import baas.infra.kafka.KafkaClusterProperties;
import baas.infra.kafka.error.ErrorContext;
import baas.infra.kafka.error.NonRetryableErrorType; // 재시도 불가 오류 유형 정의
import baas.infra.kafka.exception.ConsumerErrorHandler;
import baas.infra.kafka.exception.DefaultConsumerErrorHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.kafka.listener.ConsumerRecordRecoverer;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.util.backoff.BackOff; // Spring의 BackOff 인터페이스
import org.springframework.util.backoff.FixedBackOff; // 고정 간격 BackOff 구현체

import java.util.*;

/**
 * <p>Apache Kafka 컨슈머 관련 공통 설정을 제공하는 Spring {@code @Configuration} 클래스입니다.</p>
 *
 * <p>이 설정 클래스는 {@code infra.kafka.enabled=true} (기본값) 프로퍼티 조건이 충족될 때 활성화됩니다.
 * {@link KafkaClusterProperties}에 정의된 설정을 기반으로 Kafka {@link ConsumerFactory}와
 * {@link ConcurrentKafkaListenerContainerFactory}를 구성합니다. 이를 통해 애플리케이션 전반에서
 * 일관된 방식으로 Kafka 메시지를 소비할 수 있도록 지원합니다.</p>
 *
 * <p>주요 기능은 다음과 같습니다:</p>
 * <ul>
 * <li>{@link ConsumerFactory} 빈 생성: {@link KafkaClusterProperties#buildConsumerConfigs()}를 사용하여 Kafka 컨슈머 기본 설정을 구성합니다.</li>
 * <li>{@link ConcurrentKafkaListenerContainerFactory} 빈 생성:
 * <ul>
 * <li>DLT(Dead Letter Topic) 사용 여부에 따라 {@link DefaultErrorHandler}의 재시도 및 복구 전략이 달라집니다.</li>
 * <li>DLT 활성화 시: {@link DeadLetterPublishingRecoverer}를 사용하여 실패한 메시지를 DLT로 전송합니다.
 * 재시도 횟수와 간격은 {@link KafkaClusterProperties.DltProperties}에서 가져옵니다.</li>
 * <li>DLT 비활성화 시: 사용자가 제공한 {@link ConsumerErrorHandler} (없을 경우 {@link DefaultConsumerErrorHandler})를 통해
 * 오류를 처리하거나, {@link KafkaClusterProperties.DisabledRetryProperties}에 정의된 기본 재시도를 수행합니다.</li>
 * <li>재시도 불가 예외: {@link NonRetryableErrorType} 열거형과 {@code infra.kafka.not-retryable-exceptions} 프로퍼티를 통해
 * 지정된 예외들은 재시도 없이 즉시 처리됩니다.</li>
 * </ul>
 * </li>
 * <li>컨슈머 동시성(concurrency) 설정: {@link KafkaClusterProperties#getConsumerConcurrency()} 값을 사용하여
 * 리스너 컨테이너의 동시 실행 스레드 수를 설정합니다.</li>
 * </ul>
 *
 * @see KafkaClusterProperties
 * @see ConsumerFactory
 * @see ConcurrentKafkaListenerContainerFactory
 * @see DefaultErrorHandler
 * @see DeadLetterPublishingRecoverer
 * @see ConsumerErrorHandler
 * @see NonRetryableErrorType
 */
@Configuration
@ConditionalOnProperty(prefix = "infra.kafka", name = "enabled",
        havingValue = "true", matchIfMissing = true) // infra.kafka.enabled=true일 때만 활성화
public class KafkaConsumerConfig {

    private static final Logger log = LoggerFactory.getLogger(KafkaConsumerConfig.class);

    private final KafkaClusterProperties props; // Kafka 클러스터 및 공통 속성 주입
    private final KafkaOperations<String, Object> kafkaOps; // DLT 전송 등에 사용될 KafkaOperations 주입
    private final ObjectMapper objectMapper; // JSON 직렬화를 위한 ObjectMapper 주입

    /**
     * {@code KafkaConsumerConfig}의 생성자입니다.
     * 필요한 Kafka 클러스터 속성과 KafkaOperations 빈을 주입받습니다.
     *
     * @param props 주입될 {@link KafkaClusterProperties} 인스턴스. Kafka 연결 및 동작에 대한 전반적인 설정을 담고 있습니다.
     * @param kafkaOps 주입될 {@link KafkaOperations} 인스턴스. 주로 {@link DeadLetterPublishingRecoverer}에서 DLT로 메시지를 전송할 때 사용됩니다.
     */
    public KafkaConsumerConfig(KafkaClusterProperties props,
                               @Qualifier("kafkaTemplate") KafkaOperations<String, Object> kafkaOps, ObjectMapper objectMapper) {
        this.props = props;
        this.kafkaOps = kafkaOps;
        this.objectMapper = objectMapper; // JSON 직렬화/역직렬화에 사용될 ObjectMapper
    }

    /**
     * Kafka 메시지를 소비하기 위한 {@link ConsumerFactory} 인스턴스를 생성하여 빈으로 등록합니다.
     * 이 컨슈머 팩토리는 {@link KafkaClusterProperties#buildConsumerConfigs()} 메소드를 통해 반환된
     * 설정을 사용하여 Kafka 컨슈머의 기본 동작(예: 부트스트랩 서버, 역직렬화기, 그룹 ID 등)을 구성합니다.
     * 값(value)의 타입은 {@code Object}로 지정되어, 다양한 타입의 메시지를 {@link org.springframework.kafka.support.serializer.JsonDeserializer}를 통해
     * 유연하게 처리할 수 있도록 합니다.
     *
     * @return 구성된 {@link ConsumerFactory<String, Object>} 인스턴스.
     */
    @Bean
    public ConsumerFactory<String, Object> consumerFactory() {
        Map<String, Object> cfg = props.buildConsumerConfigs(); // KafkaClusterProperties에서 컨슈머 설정 빌드

        // JSON 역직렬화기 설정: ObjectMapper를 사용하여 JSON 메시지를 역직렬화
        JsonDeserializer<Object> valueDeserializer = new JsonDeserializer<>(Object.class, objectMapper, false);
        List<String> trustedPackages = new ArrayList<>(props.getConsumerTrustedPackages());
        if(trustedPackages.isEmpty() || (trustedPackages.size() == 1 && "*".equals(trustedPackages.get(0)))) {
            log.warn("Kafka 컨슈머 신뢰 패키지(trusted packages)가 비어 있거나 '*'만 포함하고 있습니다. " +
                    "이는 보안상 위험합니다. 'infra.kafka.consumer-trusted-packages'에 구체적인 패키지를 설정해 주세요. " +
                    "최소한의 기본 패키지 목록으로 대체합니다.");
            trustedPackages = List.of("baas.infra.kafka.model", "java.util", "java.lang", "java.time");
        } else if (trustedPackages.contains("*")) {
            log.warn("Kafka 컨슈머 신뢰 패키지('infra.kafka.consumer-trusted-packages')에 '*'가 포함되어 있습니다. " +
                    "이는 보안상 위험하므로 운영 환경에서는 사용을 피해야 합니다. " +
                    "나머지 패키지들도 반드시 필요한 경우에만 포함되었는지 확인하세요.");
        }
        log.info("Kafka 컨슈머 신뢰 패키지 목록: {}", trustedPackages);
        valueDeserializer.addTrustedPackages(trustedPackages.toArray(new String[0]));
        // valueDeserializer.setRemoveTypeHeaders(false); // 기본값. 타입 헤더 사용 방식이 다를 경우 조정하세요.
        DefaultKafkaConsumerFactory<String, Object> factory = new DefaultKafkaConsumerFactory<>(cfg);
        factory.setKeyDeserializer(new StringDeserializer());
        factory.setValueDeserializer(valueDeserializer);

        return factory;
    }

    // isAssignableFrom으로 "java.lang.Class<capture<?>>'에서 'java.lang.Class<? extends java.lang.Exception>'(으)로" 형 변환 런타임에 안전.
    // notRetryables 세트에 Class<? extends Exception> 타입의 객체만 추가되도록 하여 "확인되지 않은 대입: 'java.lang.Class[]'을(를) 'java.lang.Class<? extends java.lang.Exception>...'에" 관하여 안전
    /**
     * <p>Kafka 메시지 리스너를 위한 {@link ConcurrentKafkaListenerContainerFactory}를 생성하여 빈으로 등록합니다.</p>
     *
     * <p>이 팩토리는 {@code @KafkaListener} 어노테이션이 붙은 메소드가 메시지를 수신할 수 있도록 컨테이너를 생성하는 데 사용됩니다.
     * 주요 구성은 다음과 같습니다:</p>
     * <ul>
     * <li><strong>컨슈머 팩토리:</strong> 위에서 정의한 {@link #consumerFactory()}를 사용합니다.</li>
     * <li><strong>동시성:</strong> {@link KafkaClusterProperties#getConsumerConcurrency()} 값을 사용하여 리스너 컨테이너의 동시 실행 스레드 수를 설정합니다.</li>
     * <li><strong>오류 처리기 (CommonErrorHandler):</strong>
     * <ul>
     * <li><strong>DLT 활성화 시 ({@code props.getDlt().isEnabled() == true}):</strong>
     * {@link DeadLetterPublishingRecoverer}를 사용하는 {@link DefaultErrorHandler}가 설정됩니다.
     * 실패한 메시지는 {@link KafkaClusterProperties.DltProperties#getRetryAttempts()}에 정의된 횟수만큼 재시도 후,
     * 원본 토픽명 + {@link KafkaClusterProperties.DltProperties#getTopicSuffix()}로 구성된 DLT로 전송됩니다.
     * 재시도 간격은 {@link KafkaClusterProperties.DltProperties#getRetryIntervalMs()}로 고정됩니다.
     * </li>
     * <li><strong>DLT 비활성화 시:</strong>
     * 애플리케이션 컨텍스트에서 {@link ConsumerErrorHandler}의 구현체를 찾아 사용합니다. 만약 사용자 정의 빈이 없다면,
     * {@link DefaultConsumerErrorHandler} (로그만 남기고 infra 기본 로직 수행을 유도)가 기본으로 사용됩니다.
     * 재시도 횟수와 간격은 {@link KafkaClusterProperties.DisabledRetryProperties} 설정을 따릅니다.
     * {@link ConsumerErrorHandler#handleError(ErrorContext)}가 {@code false}를 반환하면, 메시지는 최종적으로 폐기됩니다.
     * </li>
     * </ul>
     * </li>
     * <li><strong>재시도 불가 예외 (Not-Retryable Exceptions):</strong>
     * {@link NonRetryableErrorType} 열거형에 정의된 예외들과 {@code infra.kafka.not-retryable-exceptions} 프로퍼티를 통해
     * 외부 설정으로 추가된 예외 클래스들이 재시도 불가 목록으로 등록됩니다. 이러한 예외 발생 시에는 설정된 재시도 로직을 건너뛰고
     * 즉시 복구 로직(DLT 전송 또는 폐기)이 실행됩니다.
     * </li>
     * </ul>
     *
     * @param cf Kafka 컨슈머 팩토리 ({@link #consumerFactory()}에서 생성된 빈이 주입됨).
     * @param handlerProvider 애플리케이션에서 선택적으로 제공할 수 있는 {@link ConsumerErrorHandler} 빈을 가져오기 위한 {@link ObjectProvider}.
     * DLT가 비활성화되었을 때 사용됩니다.
     * @return 구성된 {@link ConcurrentKafkaListenerContainerFactory<String, Object>} 인스턴스.
     */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, Object> kafkaListenerContainerFactory(
            ConsumerFactory<String, Object> cf, // 주입된 ConsumerFactory
            ObjectProvider<ConsumerErrorHandler> handlerProvider) { // 사용자 정의 ConsumerErrorHandler 주입을 위한 ObjectProvider

        var factory = new ConcurrentKafkaListenerContainerFactory<String, Object>();
        factory.setConsumerFactory(cf); // 컨슈머 팩토리 설정

        // 컨슈머 동시성 설정 (application.yml 등에서 설정 가능)
        if (props.getConsumerConcurrency() > 0) {
            factory.setConcurrency(props.getConsumerConcurrency());
        }

        //=== 공통 재시도 불가(not-retryable) 예외 목록 구성 ===
        // DefaultErrorHandler에 추가될 재시도 불가 예외 클래스들을 담는 Set
        Set<Class<? extends Exception>> notRetryables = new HashSet<>();

        // 1) NonRetryableErrorType Enum에 정의된 고정 예외 클래스들 추가
        for (NonRetryableErrorType t : NonRetryableErrorType.values()) {
            Class<? extends Exception> throwableType = t.getExceptionClass();
            // DefaultErrorHandler는 Exception 타입만 받으므로, Exception의 하위 타입인지 확인
            if (Exception.class.isAssignableFrom(throwableType)) {
                notRetryables.add(throwableType); // 안전한 캐스팅
            } else {
                log.warn("NonRetryableErrorType {} provides a Throwable ({}) that is not an Exception. It will be ignored for DefaultErrorHandler.",
                        t, throwableType.getName());
            }
        }

        // 2) YAML 등 외부 설정(infra.kafka.not-retryable-exceptions)을 통해 FQCN으로 지정된 동적 예외 클래스들 추가
        for (String fqn : props.getNotRetryableExceptions()) {
            try {
                Class<?> c = Class.forName(fqn); // FQCN으로부터 클래스 로드
                if (Exception.class.isAssignableFrom(c)) { // Exception의 하위 타입인지 확인
                    notRetryables.add(castToExceptionClass(c)); // 안전한 캐스팅
                } else {
                    log.warn("Class {} from YAML (not-retryable-exceptions) is not an Exception and will be ignored.", fqn);
                }
            } catch (ClassNotFoundException e) {
                log.warn("Invalid FQCN for not-retryable exception from YAML: {}. Class not found.", fqn, e);
            }
            // ClassCastException은 isAssignableFrom 체크로 인해 발생하지 않을 것으로 예상됨
        }

        // === ErrorHandler 구성 ===
        var dlt = props.getDlt(); // DLT 관련 설정 가져오기
        DefaultErrorHandler errorHandler; // 사용할 Spring Kafka의 DefaultErrorHandler

        if (dlt.isEnabled()) {
            // -- DLT 사용 --
            // DeadLetterPublishingRecoverer: 실패한 레코드를 다른 토픽(DLT)으로 보내는 역할
            DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                    kafkaOps, // DLT 전송에 사용할 KafkaTemplate (KafkaOperations)
                    // DLT 토픽 결정 함수: 원본토픽 + 접미사, 파티션은 원본 레코드와 동일하게 유지 (null이면 자동 선택)
                    (rec, ex) -> new TopicPartition(rec.topic() + dlt.getTopicSuffix(), rec.partition())
            );

            // DLT 사용 시 재시도 설정: FixedBackOff (고정 간격)
            // dlt.getRetryAttempts()는 총 시도 횟수 (최초 1회 + 재시도 N회). FixedBackOff의 maxAttempts는 재시도 횟수임.
            long totalAttempts = Math.max(dlt.getRetryAttempts(), 1L); // 최소 1번은 시도 (즉, 재시도 0회)
            FixedBackOff dltBackOff = new FixedBackOff(dlt.getRetryIntervalMs(), totalAttempts - 1); // 재시도 간격, 재시도 횟수

            errorHandler = new DefaultErrorHandler(recoverer, dltBackOff); // DLT 리커버러와 BackOff 설정으로 errorHandler 생성

            log.info("DLT enabled for Kafka consumers. Suffix='{}', Total attempts={}, Interval={}ms. Non-retryable exceptions will bypass retries and go to DLT.",
                    dlt.getTopicSuffix(), totalAttempts, dlt.getRetryIntervalMs());

        } else {
            // -- DLT 미사용 --
            // 사용자 정의 ConsumerErrorHandler가 있으면 그것을 사용, 없으면 DefaultConsumerErrorHandler 사용
            ConsumerErrorHandler handler = handlerProvider.getIfAvailable(DefaultConsumerErrorHandler::new);
            var retryCfg = props.getRetryDisabled(); // DLT 미사용 시 재시도 설정

            // DLT 미사용 시 재시도 설정: FixedBackOff 또는 BackOff 없음
            // retryCfg.getAttempts()는 총 시도 횟수. 0이면 재시도 없음 (즉시 리커버러 호출).
            // 1이면 최초 시도 후 실패 시 즉시 리커버러 호출 (재시도 0회).
            // FixedBackOff의 maxAttempts는 재시도 횟수이므로 (총 시도 횟수 - 1)
            BackOff backOff = (retryCfg.getAttempts() > 0)
                    ? new FixedBackOff(retryCfg.getIntervalMs(), retryCfg.getAttempts() - 1)
                    : null; // attempts가 0이면 backOff 없이 즉시 리커버러(handler) 호출
            ConsumerRecordRecoverer handlerFn = (rec, ex) -> {
                ErrorContext ctx = ErrorContext.from(rec, ex);
                boolean consumedByHandler = handler.handleError(ctx);
                if (!consumedByHandler) {
                    log.warn("Record discarded by infra's DefaultErrorHandler after ConsumerErrorHandler returned false. Topic={}, Partition={}, Offset={}, Exception={}",
                            ctx.topic(), ctx.partition(), ctx.offset(), ex.getClass().getSimpleName());
                }
            };

            // DLT 미사용 시 리커버러: 주입된 ConsumerErrorHandler를 호출
            if (backOff != null) {
                errorHandler = new DefaultErrorHandler(handlerFn, backOff);
            } else {
                errorHandler = new DefaultErrorHandler(handlerFn); // null-safe 생성자
            }

            log.info("DLT disabled for Kafka consumers. Using ConsumerErrorHandler: '{}'. Total attempts={}, Interval={}ms. Non-retryable exceptions will bypass retries and call handler.",
                    handler.getClass().getSimpleName(),
                    retryCfg.getAttempts(), retryCfg.getIntervalMs());
        }

        // 구성된 errorHandler에 공통 재시도 불가 예외들 추가
        if (!notRetryables.isEmpty()) {
            @SuppressWarnings("unchecked")
            Class<? extends Exception>[] exceptionArray = notRetryables.toArray(new Class[0]);
            errorHandler.addNotRetryableExceptions(exceptionArray);
            if (log.isDebugEnabled()) {
                log.debug("Added the following non-retryable exceptions to DefaultErrorHandler: {}", notRetryables);
            }
        }
        factory.setCommonErrorHandler(errorHandler); // 팩토리에 공통 에러 핸들러 설정

        return factory;
    }

    @SuppressWarnings("unchecked")
    private static Class<? extends Exception> castToExceptionClass(Class<?> clazz) {
        if (!Exception.class.isAssignableFrom(clazz)) {
            log.warn("Skipping non-Exception type: {}", clazz.getName());
            throw new IllegalArgumentException("Not an Exception subclass: " + clazz.getName());
        }
        return (Class<? extends Exception>) clazz;
    }
}