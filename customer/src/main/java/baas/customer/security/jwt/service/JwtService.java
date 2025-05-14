package baas.customer.security.jwt.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Optional;

public interface JwtService {
    String createAccessToken(String email);
    String createRefreshToken();
    void sendTokens(HttpServletResponse res, String accessToken, String refreshToken);
    Optional<String> extractAccessToken(HttpServletRequest req);
    Optional<String> extractRefreshToken(HttpServletRequest req);
    Optional<String> extractEmail(String token);

    boolean isValid(String token);
}
