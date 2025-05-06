package baas.gateway.security;

import baas.gateway.error.ErrorResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.server.authorization.ServerAccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Component
public class RestAccessDeniedHandler implements ServerAccessDeniedHandler {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, AccessDeniedException denied) {
        ErrorResponse body = new ErrorResponse(
                Instant.now().toString(),
                false,
                "AUTH_403_1",
                "권한이 없습니다."
        );
        byte[] bytes;
        try{
            bytes = mapper.writeValueAsBytes(body);
        } catch (JsonProcessingException ex1){
            bytes = ("{\"timestamp\":\""+Instant.now()+"\",\"success\":false,\"code\":\"AUTH_403_1\",\"reason\":\"권한이 없습니다.\"}").getBytes();
        }

        exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }
}
