package baas.gateway.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.web.server.SecurityWebFilterChain;

import java.util.List;

@Configuration
public class SecurityDebugConfig {
    private static final Logger log = LoggerFactory.getLogger(SecurityDebugConfig.class);

    @Bean
    public ApplicationRunner printSecurityFilters(List<SecurityWebFilterChain> chains) {
        return args -> {
            log.debug("=== Spring Security WebFlux FilterChain ===");
            for (SecurityWebFilterChain chain : chains) {
                chain.getWebFilters()
                        .doOnNext(f -> log.debug("  filter → {}", f.getClass().getName()))
                        .subscribe();  // ← 구독을 해야 doOnNext가 실행됩니다
            }
        };
    }
}
