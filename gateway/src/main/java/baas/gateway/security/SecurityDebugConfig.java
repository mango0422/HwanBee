package baas.gateway.security;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Configuration
public class SecurityDebugConfig {
    private static final Logger log = LoggerFactory.getLogger(SecurityDebugConfig.class);

    @Bean
    public ApplicationRunner printSecurityFilters(SecurityWebFilterChain chain) {
        return args -> {
            log.debug("=== Spring Security WebFlux FilterChain ===");
            chain.getWebFilters()
                    .doOnEach(f -> log.debug("  filter → {}", f.getClass().getName()));
        };
    }
}
