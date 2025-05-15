package baas.customer.security.config;

import baas.customer.member.repository.MemberRepository;
import baas.customer.security.customlogin.filter.CustomJsonMemberNamePasswordAuthenticationFilter;
import baas.customer.security.customlogin.handler.LoginFailureHandler;
import baas.customer.security.customlogin.handler.LoginSuccessHandler;
import baas.customer.security.customlogin.service.CustomLoginMemberService;
import baas.customer.security.exception.CustomAuthenticationEntryPoint;
import baas.customer.security.exception.RestAccessDeniedHandler;
import baas.customer.security.jwt.filter.JwtAuthenticationProcessingFilter;
import baas.customer.security.jwt.repository.RefreshTokenRepository;
import baas.customer.security.jwt.service.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.security.reactive.PathRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.logout.LogoutFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {


    private final ObjectMapper objectMapper;
    private final CustomLoginMemberService customLoginMemberService;
    private final JwtAuthenticationProcessingFilter jwtAuthenticationProcessingFilter;
    private final LoginSuccessHandler loginSuccessHandler;
    private final LoginFailureHandler loginFailureHandler;


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
        CustomAuthenticationEntryPoint authenticationEntryPoint,
        RestAccessDeniedHandler accessDeniedHandler) throws Exception {
        http
                // [PART 1]
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement((sessionManagement) ->
                        sessionManagement.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)

                // [PART 2]
                //== URL별 권한 관리 옵션 ==//
                .authorizeHttpRequests((authz) -> authz
                        .requestMatchers(
                                "/api/customers/v1/login"
                        ).anonymous() // 로그인되지 않은 사용자만 접근 가능
                        .requestMatchers(
                            "/api/customers/v1/join",
                            "/api/customers/v1/auth",
                                "/.well-known/jwks.json"
                        ).permitAll() // 해당 요청은 모두 허용

                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**",
                                "/swagger-resources/**",
                                "/webjars/**").permitAll()
                        .anyRequest().authenticated() // 위를 제외한 나머지는 모두 인증이 필요
                )


                // Custom Exception Handling
                .exceptionHandling(exceptionHandling ->
                        exceptionHandling
                            .authenticationEntryPoint(authenticationEntryPoint)
                            .accessDeniedHandler(accessDeniedHandler)
                );

        // [PART4]
        // 원래 스프링 시큐리티 필터 순서가 LogoutFilter 이후에 로그인 필터 동작
        // 따라서, LogoutFilter 이후에 우리가 만든 필터 동작하도록 설정
        // 순서 : LogoutFilter -> JwtAuthenticationProcessingFilter -> CustomJsonMemberNamePasswordAuthenticationFilter
        http.addFilterAfter(customJsonMemberNamePasswordAuthenticationFilter(), LogoutFilter.class);
        http.addFilterBefore(jwtAuthenticationProcessingFilter, CustomJsonMemberNamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CustomAuthenticationEntryPoint customAuthenticationEntryPoint() {
        return new CustomAuthenticationEntryPoint(objectMapper);
    }

    @Bean
    public RestAccessDeniedHandler restAccessDeniedHandler() {
        return new RestAccessDeniedHandler(objectMapper);
    }

    @Bean
    public AuthenticationManager authenticationManager() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setPasswordEncoder(passwordEncoder());
        provider.setUserDetailsService(customLoginMemberService);
        return new ProviderManager(provider);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    } // 패스워드 인코더





    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        // TODO: 이 부분은 나중에 삭제해야 됨
        //configuration.setAllowedMethods(Arrays.asList("*")); // 모든 HTTP 메서드 허용
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.asList("*")); // 변경된 설정
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "OPTIONS", "DELETE", "PUT", "PATCH"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    } // CORS 설정

    @Bean
    public WebSecurityCustomizer webSecurityCustomizer() {
        return (web) -> web.ignoring().requestMatchers(String.valueOf(PathRequest.toStaticResources().atCommonLocations()));
    } // 정적 리소스 보안 필터 해제

    @Bean
    public CustomJsonMemberNamePasswordAuthenticationFilter customJsonMemberNamePasswordAuthenticationFilter() {
        CustomJsonMemberNamePasswordAuthenticationFilter customJsonMemberNamePasswordAuthenticationFilter =
                new CustomJsonMemberNamePasswordAuthenticationFilter(objectMapper);
        customJsonMemberNamePasswordAuthenticationFilter.setAuthenticationManager(authenticationManager());
        customJsonMemberNamePasswordAuthenticationFilter.setAuthenticationSuccessHandler(loginSuccessHandler);
        customJsonMemberNamePasswordAuthenticationFilter.setAuthenticationFailureHandler(loginFailureHandler);
        return customJsonMemberNamePasswordAuthenticationFilter;
    }


}
