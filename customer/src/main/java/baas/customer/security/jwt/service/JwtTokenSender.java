package baas.customer.security.jwt.service;


import com.fasterxml.jackson.databind.ObjectMapper;

import baas.common.response.SuccessResponse;
import baas.customer.member.dto.response.MemberLoginResDto;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import org.springframework.http.MediaType;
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

    public void writeJsonResponse(HttpServletResponse response, MemberLoginResDto body) {
        SuccessResponse<MemberLoginResDto> resp =
            SuccessResponse.onSuccess(HttpServletResponse.SC_OK, body);


        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        try {
            response.getWriter().write(objectMapper.writeValueAsString(resp));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
