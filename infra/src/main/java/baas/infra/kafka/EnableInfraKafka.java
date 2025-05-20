package baas.infra.kafka;

import org.springframework.context.annotation.Import;
import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import({ KafkaClusterProperties.class, KafkaProducerConfig.class })
public @interface EnableInfraKafka {
    /**
     * infra.kafka.enabled 프로퍼티를 통해 켜고 끌 수도 있도록 추가 옵션을 선언할 수 있습니다.
     */
    boolean autoConfigure() default true;
}
