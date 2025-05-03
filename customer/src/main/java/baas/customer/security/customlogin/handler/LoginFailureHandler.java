package baas.customer.security.customlogin.handler;


import baas.customer.member.dto.response.MemberLoginResDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@RequiredArgsConstructor
@Component
public class LoginFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    private final ObjectMapper objectMapper;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws
            IOException {
        // 여기에 실패 처리 로직을 구현합니다.
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        MemberLoginResDto memberLoginRes = MemberLoginResDto.builder()
                .success(false)
                .message("로그인 실패")
                .accessToken("")
                .refreshToken("")
                .build();

        try {
            String jsonResponse = objectMapper.writeValueAsString(memberLoginRes);
            response.getWriter().write(jsonResponse);
        } catch (IOException e) {
            log.error("응답 작성 중 에러 발생", e);

        }

    }
}
