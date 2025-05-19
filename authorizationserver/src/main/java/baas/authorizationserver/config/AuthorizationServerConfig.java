package baas.authorizationserver.config;

import baas.authorizationserver.adapter.RegisteredClientMapper;
import baas.authorizationserver.repository.RegisteredClientEntityRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.RequestMatcher;

@Configuration
public class AuthorizationServerConfig {

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    public SecurityFilterChain authServerSecurityChain(HttpSecurity http) throws Exception {
        // 1) 인스턴스 생성
        OAuth2AuthorizationServerConfigurer authzConfigurer =
                new OAuth2AuthorizationServerConfigurer();

        // 2) 엔드포인트 매처 가져오기
        RequestMatcher endpoints = authzConfigurer.getEndpointsMatcher();

        // 3) /oauth2/** 전용 처리
        http
                .securityMatcher(endpoints)
                .authorizeHttpRequests(authorize -> authorize
                        .anyRequest().authenticated()
                )
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers(endpoints)
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint("/auth/login"))
                )
                // 4) DSL 적용: apply() 로 configurer를 직접 체인에 연결
                .with(authzConfigurer, Customizer.withDefaults());

        return http.build();
    }

    /**
     * 2) 일반 폼 로그인 및 기타 요청 처리 체인
     */
    @Bean
    public SecurityFilterChain defaultSecurityChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/assets/**", "/login", "/error", "/api/users").permitAll()
                        .anyRequest().authenticated()
                )
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(form -> form
                        .loginPage("/auth/login")
                        .loginProcessingUrl("/auth/login")
                        .defaultSuccessUrl("/",true)
                        .permitAll()
                );

        return http.build();
    }

    /**
     * OAuth2 Issuer 및 엔드포인트 설정
     */
    @Bean
    public AuthorizationServerSettings authorizationServerSettings() {
        return AuthorizationServerSettings.builder()
                .issuer("http://localhost:9000")
                .build();
    }

    @Bean
    public RegisteredClientRepository registeredClientRepository(
            RegisteredClientEntityRepository registeredClientEntityRepository) {
        return new RegisteredClientRepository() {
            @Override
            public void save(RegisteredClient registeredClient) {
                registeredClientEntityRepository.save(RegisteredClientMapper.toEntity(registeredClient));
            }
            @Override
            public RegisteredClient findById(String id) {
                return registeredClientEntityRepository.findById(Long.valueOf(id))
                        .map(RegisteredClientMapper::toModel)
                        .orElse(null);
            }
            @Override
            public RegisteredClient findByClientId(String clientId) {
                return registeredClientEntityRepository.findByClientId(clientId)
                        .map(RegisteredClientMapper::toModel)
                        .orElse(null);
            }
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


}
