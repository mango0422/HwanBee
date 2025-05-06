package baas.customer.security.config;

import com.auth0.jwt.algorithms.Algorithm;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
public class JwtConfig {

    private final String secretKey;
    private final int accessTokenExpirationPeriod;
    private final int refreshTokenExpirationPeriod;
    private final String accessTokenName;
    private final String refreshTokenName;
    private final String frontendUrl;
    private final Algorithm algorithm;

    public static final String ACCESS_TOKEN_SUBJECT = "AccessToken";
    public static final String REFRESH_TOKEN_SUBJECT = "RefreshToken";




    public JwtConfig(
            @Value("${jwt.secretKey}") String secretKey,
            @Value("${jwt.access.expiration}") int accessTokenExpirationPeriod,
            @Value("${jwt.refresh.expiration}") int refreshTokenExpirationPeriod,
            @Value("${jwt.access.cookie}") String accessTokenName,
            @Value("${jwt.refresh.cookie}") String refreshTokenName,
            @Value("${jwt.redirect-uri}") String frontendUrl
    ) {
        this.secretKey = secretKey;
        this.accessTokenExpirationPeriod = accessTokenExpirationPeriod;
        this.refreshTokenExpirationPeriod = refreshTokenExpirationPeriod;
        this.accessTokenName = accessTokenName;
        this.refreshTokenName = refreshTokenName;
        this.frontendUrl = frontendUrl;
        this.algorithm = initializeAlgorithm(secretKey);
    }

    private Algorithm initializeAlgorithm(String secretKey) {
        if (secretKey == null || secretKey.trim().isEmpty()) {
            throw new IllegalArgumentException("Secret key must not be null or empty");
        }
        return Algorithm.HMAC512(secretKey);
    }
}
