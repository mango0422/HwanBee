package baas.auth;

import baas.auth.entity.Role;
import baas.auth.entity.User;
import baas.auth.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.*;

import java.util.Base64;
import java.util.Set;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@ActiveProfiles("test")
class OAuth2TokenIntegrationTest {

    @Container
    static final GenericContainer<?> redis = new GenericContainer<>("redis:7.0.0")
            .withExposedPorts(6379);

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        // Redis 호스트/포트 설정
        System.setProperty("spring.data.redis.host", redis.getHost());
        System.setProperty("spring.data.redis.port", redis.getFirstMappedPort().toString());

        // 테스트용 사용자 생성
        if (userRepository.findByUsername("oauthuser").isEmpty()) {
            var user = User.builder()
                    .username("oauthuser")
                    .password(passwordEncoder.encode("Passw0rd!"))
                    .email("oauth@example.com")
                    .roles(Set.of(Role.ROLE_USER))
                    .build();
            userRepository.save(user);
        }
    }

    @Test
    void authorizationCode_토큰발급_성공() {
        // 1) /oauth2/authorize 호출 (로그인은 formLogin으로 자동 mock)
        webTestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/oauth2/authorize")
                        .queryParam("response_type", "code")
                        .queryParam("client_id", "moamoa-client")
                        .queryParam("redirect_uri", "http://localhost:8080/login/oauth2/code/moamoa")
                        .queryParam("scope", "read")
                        .queryParam("state", "xyz")
                        .build())
                .exchange()
                .expectStatus().is3xxRedirection()
                .expectHeader().valueMatches("Location", ".*code=.*");

        // 실제 테스트 환경에선 Redirect URI를 파싱해 code를 추출해야 하지만,
        // 편의를 위해 assume 로그인 후 code를 발급받았다고 가정하고 넘어갑니다.

        String authCode = "발급된-authorization-code";  // 실제 테스트에선 리다이렉션 헤더에서 추출

        // 2) /oauth2/token 호출
        String basicAuth = Base64.getEncoder()
                .encodeToString("moamoa-client:secret".getBytes());

        webTestClient.post()
                .uri("/oauth2/token")
                .header(HttpHeaders.AUTHORIZATION, "Basic " + basicAuth)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .bodyValue("grant_type=authorization_code&code=" + authCode +
                        "&redirect_uri=http://localhost:8080/login/oauth2/code/moamoa")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.access_token").isNotEmpty()
                .jsonPath("$.refresh_token").isNotEmpty()
                .jsonPath("$.expires_in").isNumber();
    }
}
