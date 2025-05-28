package baas.remittance.global.exception;

import baas.remittance.dto.response.ErrorResponseDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

@Component
public class GlobalErrorWebExceptionHandler implements WebExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalErrorWebExceptionHandler.class);
    private final ObjectMapper mapper;

    public GlobalErrorWebExceptionHandler(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Mono<Void> handle(@NonNull ServerWebExchange exchange, @NonNull Throwable ex) {
        ErrorResponseDto errorResponse = resolveErrorResponse(ex);
        byte[] body = serialize(errorResponse);

        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.valueOf(errorResponse.status()));
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        response.getHeaders().setContentLength(body.length);

        log.error("[GlobalExceptionHandler] {}: {}", errorResponse.code(), errorResponse.message(), ex);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(body)));
    }

    private ErrorResponseDto resolveErrorResponse(Throwable ex) {
        if (ex instanceof RemittanceException re) {
            var reason = re.getErrorReason();
            return ErrorResponseDto.of(reason);
        }

        return ErrorResponseDto.of(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "INTERNAL_SERVER_ERROR",
                ex.getMessage() != null ? ex.getMessage() : "알 수 없는 서버 오류"
        );
    }

    private byte[] serialize(ErrorResponseDto error) {
        try {
            return mapper.writeValueAsBytes(error);
        } catch (JsonProcessingException e) {
            log.error("Serialization failed", e);
            return "{\"success\":false,\"message\":\"Serialization Error\"}".getBytes();
        }
    }
}
