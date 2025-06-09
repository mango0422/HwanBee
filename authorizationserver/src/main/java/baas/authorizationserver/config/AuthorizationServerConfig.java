package baas.authorizationserver.config;

import baas.authorizationserver.adapter.RegisteredClientMapper;
import baas.authorizationserver.repository.RegisteredClientEntityRepository;
import baas.member.domain.Member;
import baas.member.repository.MemberRepository;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.RequestMatcher;

@RequiredArgsConstructor
@Configuration
public class AuthorizationServerConfig {
    @Value("${baas.auth.issuer-uri}")
    private String jwkSetUri;

    private final MemberRepository memberRepository;

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    public SecurityFilterChain authServerSecurityChain(HttpSecurity http) throws Exception {
        // 1) 인스턴스 생성
        OAuth2AuthorizationServerConfigurer authzConfigurer =
                new OAuth2AuthorizationServerConfigurer();
        authzConfigurer.oidc(Customizer.withDefaults());

        authzConfigurer
                .authorizationEndpoint(authorizationEndpoint ->
                        authorizationEndpoint.consentPage("/oauth2/consent")
                );

        // 2) 엔드포인트 매처 가져오기
        RequestMatcher endpoints = authzConfigurer.getEndpointsMatcher();

        // 3) /oauth2/** 전용 처리
        http
                .securityMatcher(endpoints)
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/.well-known/**").permitAll()
                        .anyRequest().authenticated()
                )
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers(endpoints)
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint("/auth/login"))
                )

                .with(authzConfigurer, Customizer.withDefaults());

        return http.build();
    }


    @Bean
    public SecurityFilterChain defaultSecurityChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/.well-known/**").permitAll()
                        .requestMatchers("/assets/**", "/auth/login", "/error", "/api/users").permitAll()
                        .anyRequest().authenticated()
                )
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(form -> form
                        .loginPage("/auth/login")
                        .loginProcessingUrl("/auth/login")
                        .defaultSuccessUrl("/",false)
                        .permitAll()
                );

        return http.build();
    }


    @Bean
    public AuthorizationServerSettings authorizationServerSettings() {
        return AuthorizationServerSettings.builder()
                .issuer(jwkSetUri)
                .build();
    }



    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
        //return NoOpPasswordEncoder.getInstance();
    }

    @Bean
    public OAuth2TokenCustomizer<JwtEncodingContext> jwtCustomizer() {
        return context -> {
            // 오직 액세스 토큰에만 적용
            if (OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType())) {
                // sub 클레임에 들어간 이메일
                String email = context.getPrincipal().getName();

                // 이메일로 회원 조회 → userId 꺼내 추가
                memberRepository.findByEmail(email)
                        .map(member -> member.getId())
                        .ifPresent(id -> context.getClaims().claim("userId", id));
            }
        };
    }


}
