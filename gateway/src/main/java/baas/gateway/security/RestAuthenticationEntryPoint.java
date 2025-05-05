package baas.gateway.security;

import baas.gateway.error.ErrorResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.server.ServerAuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Component
public class RestAuthenticationEntryPoint implements ServerAuthenticationEntryPoint {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public Mono<Void> commence(ServerWebExchange ex, AuthenticationException e) {
        ex.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        ex.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        ErrorResponse body = new ErrorResponse(
                Instant.now().toString(),
                false,
                "AUTH_401_2",
                "인증이 필요합니다."
        );
        byte[] b;
        try {
            b = mapper.writeValueAsBytes(body);
        } catch (JsonProcessingException ex1){
            b = ("{\"timestamp\":\""+Instant.now()+"\",\"success\":false,\"code\":\"AUTH_401_2\",\"reason\":\"Serialization error\"}").getBytes();
        }
        return ex.getResponse().writeWith(Mono.just(ex.getResponse().bufferFactory().wrap(b)));
    }
}
