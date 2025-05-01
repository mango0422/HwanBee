package baas.customer.security.jwt.service;


import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;

@RequiredArgsConstructor
@Component
public class JwtTokenSender {
    private final ObjectMapper objectMapper;

    public void addCookie(HttpServletResponse res, String name, String token, String path, int maxAge, boolean httpOnly) {
        Cookie c = new Cookie(name, token);
        c.setPath(path);
        c.setMaxAge(maxAge);
        c.setHttpOnly(httpOnly);
        res.addCookie(c);
    }

    public void writeJsonResponse(HttpServletResponse res, Object body) {
        res.setContentType("application/json;charset=UTF-8");
        res.setStatus(HttpServletResponse.SC_OK);
        try {
            res.getWriter().write(objectMapper.writeValueAsString(body));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
