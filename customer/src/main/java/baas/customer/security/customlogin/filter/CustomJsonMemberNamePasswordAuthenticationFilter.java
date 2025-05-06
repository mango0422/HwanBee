package baas.customer.security.customlogin.filter;

import baas.customer.security.customlogin.dto.LoginRequestDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.util.StringUtils;

import java.io.IOException;


public class CustomJsonMemberNamePasswordAuthenticationFilter extends AbstractAuthenticationProcessingFilter {

    private static final String APPLICATION_JSON = MediaType.APPLICATION_JSON_VALUE;
    private static final String CONTENT_TYPE_HEADER = HttpHeaders.CONTENT_TYPE;
    private final ObjectMapper objectMapper;

    public CustomJsonMemberNamePasswordAuthenticationFilter(ObjectMapper objectMapper) {
        super("/api/customers/v1/login");
        this.objectMapper = objectMapper;
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException, IOException {
        String contentType = request.getHeader(CONTENT_TYPE_HEADER);

        if (!StringUtils.startsWithIgnoreCase(contentType, APPLICATION_JSON)) {
            throw new AuthenticationServiceException(
                    String.format("Authentication Content-Type not supported: %s", contentType)
            );
        }

        LoginRequestDto login = objectMapper.readValue(request.getInputStream(), LoginRequestDto.class);

        UsernamePasswordAuthenticationToken authRequest = new UsernamePasswordAuthenticationToken(login.getEmail(), login.getPassword());

        return this.getAuthenticationManager().authenticate(authRequest);

    }
}
