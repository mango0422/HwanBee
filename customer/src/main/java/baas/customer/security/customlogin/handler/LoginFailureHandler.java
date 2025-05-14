package baas.customer.security.customlogin.handler;


import baas.common.ErrorReason;
import baas.common.error.ErrorResponse;
import baas.customer.member.dto.response.MemberLoginResDto;
import com.fasterxml.jackson.databind.ObjectMapper;

import baas.customer.member.exception.MemberErrorCode;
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
        ErrorReason er = MemberErrorCode.AUTHENTICATION_FAILED.getErrorReason();

        ErrorResponse commonResp = ErrorResponse.from(er);


        response.setStatus(er.getStatus());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");


        objectMapper.writeValue(response.getWriter(), commonResp);

    }
}
