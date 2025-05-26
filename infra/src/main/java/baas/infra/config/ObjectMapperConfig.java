package baas.infra.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * 애플리케이션 전역에서 일관된 JSON 직렬화 및 역직렬화를 위해
 * 중앙에서 설정된 ObjectMapper 빈을 제공합니다.
 */
@Configuration
public class ObjectMapperConfig {

    /**
     * 기본 ObjectMapper 인스턴스를 생성합니다.
     * 이 인스턴스는 다음과 같이 설정됩니다:
     * - Java 8 이상의 시간 타입의 (역)직렬화를 위해 {@link JavaTimeModule}을 등록합니다.
     * - 날짜를 타임스탬프로 쓰는 기능을 비활성화합니다.
     * - 역직렬화 시 알 수 없는 프로퍼티로 인한 실패를 비활성화하여 유연성을 높입니다.
     *
     * @return 설정된 {@link ObjectMapper} 인스턴스
     */
    @Primary
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        // Add any other common configurations, e.g., property naming strategies
        return objectMapper;
    }
}