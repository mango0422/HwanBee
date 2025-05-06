package baas.customer.security.jwt.service;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Optional;

@Component
public class JwtTokenExtractor {
    public Optional<String> fromHeader(HttpServletRequest req, String headerName) {
        return Optional.ofNullable(req.getHeader(headerName))
                .filter(h -> h.startsWith("Bearer "))
                .map(h -> h.substring(7));
    }

    public Optional<String> fromCookie(HttpServletRequest req, String cookieName) {
        if (req.getCookies() == null) return Optional.empty();
        return Arrays.stream(req.getCookies())
                .filter(c -> c.getName().equals(cookieName))
                .findFirst()
                .map(Cookie::getValue);
    }
}
