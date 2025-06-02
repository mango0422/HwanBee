package baas.auth.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;

import java.time.Duration;
import java.util.UUID;

@Configuration
public class AuthorizationServerConfig {

    /**
     * In-memory 방식 예시: MoaMoa 클라이언트 등록
     */
    @Bean
    public RegisteredClientRepository registeredClientRepository() {
        RegisteredClient moamoa = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId("moamoa-client")
                .clientSecret("{noop}secret")
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                .redirectUri("http://localhost:8080/login/oauth2/code/moamoa")
                .scope("read")
                .scope("write")
                .clientSettings(ClientSettings.builder()
//                        .requireProofKey(true)     // PKCE 강제
                        .build())
                .tokenSettings(TokenSettings.builder()
                        .accessTokenTimeToLive(Duration.ofMinutes(10))
                        .refreshTokenTimeToLive(Duration.ofDays(30))
                        .reuseRefreshTokens(false) // 회전 활성화
                        .build())
                .build();

        return new InMemoryRegisteredClientRepository(moamoa);
    }
}
