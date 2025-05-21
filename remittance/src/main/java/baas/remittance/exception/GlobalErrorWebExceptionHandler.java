package baas.remittance.exception;

import baas.remittance.dto.ErrorResponseDto;
import baas.remittance.error.RemittanceException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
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
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {

        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String code = "INTERNAL_SERVER_ERROR";
        String message = ex.getMessage();


        if (ex instanceof RemittanceException remittanceEx) {
            var reason = remittanceEx.getErrorReason();
            status = HttpStatus.valueOf(reason.getStatus());
            code = reason.getCode();
            message = reason.getReason();
        }


        ErrorResponseDto err = ErrorResponseDto.of(
                status.value(),
                code,
                message
        );

        byte[] bytes;
        try {
            bytes = mapper.writeValueAsBytes(err);
        } catch (JsonProcessingException e) {
            log.error("Serialization error", e);
            bytes = "{\"success\":false,\"message\":\"Serialization Error\"}".getBytes();
        }

        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        response.getHeaders().setContentLength(bytes.length);

        log.error("[GlobalExceptionHandler] {}: {}", code, message, ex);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
    }
}
