package baas.customer.security.jwt.service;

import baas.customer.security.config.JwtConfig;
import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import static baas.customer.security.config.JwtConfig.ACCESS_TOKEN_SUBJECT;
import static baas.customer.security.config.JwtConfig.REFRESH_TOKEN_SUBJECT;
import static java.time.temporal.ChronoUnit.SECONDS;

@RequiredArgsConstructor
@Component
public class JwtTokenProvider {
    private final JwtConfig jwtConfig;

    public String generateAccessToken(String email, Long userId) {
        Instant now = Instant.now();
        return JWT.create()
                .withKeyId(jwtConfig.getKeyId())
                .withSubject(ACCESS_TOKEN_SUBJECT)
                .withExpiresAt(Date.from(now.plus(jwtConfig.getAccessTokenExpirationPeriod(), SECONDS)))
                .withClaim("email", email)
                .withClaim("userId", userId)
                .sign(jwtConfig.getAlgorithm());
    }

    public String generateRefreshToken() {
        Instant now = Instant.now();
        return JWT.create()
                .withKeyId(jwtConfig.getKeyId())
                .withSubject(REFRESH_TOKEN_SUBJECT)
                .withJWTId(UUID.randomUUID().toString())
                .withExpiresAt(Date.from(now.plus(jwtConfig.getRefreshTokenExpirationPeriod(), SECONDS)))
                .sign(jwtConfig.getAlgorithm());
    }

    public DecodedJWT validateToken(String token) {
        return JWT.require(jwtConfig.getAlgorithm())

                .build()
                .verify(token);
    }
}

