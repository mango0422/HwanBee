package baas.remittance.global.exception;

import baas.common.ErrorReason;
import baas.common.error.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Slf4j
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {

    /**
     * RemittanceException 및 하위 예외 처리
     */
    @ExceptionHandler(RemittanceException.class)
    public Mono<ErrorResponse> handleRemittanceException(RemittanceException ex,
                                                         ServerWebExchange exchange) {
        // ① 예외 객체에서 RemittanceErrorCode를 꺼낸다.
        RemittanceErrorCode errorCode = ex.getErrorCode();
        // ② ErrorReason(상태코드, 코드, 메시지) 정보를 가져온다.
        ErrorReason errorReason = errorCode.getErrorReason();

        // ③ HTTP 상태 코드를 ErrorReason.status로 설정
        exchange.getResponse().setStatusCode(HttpStatus.valueOf(errorReason.getStatus()));

        // ④ ErrorResponse.from(...)으로 바디 생성
        ErrorResponse body = ErrorResponse.from(errorReason);
        return Mono.just(body);
    }

    /**
     * 그 외 잡히지 않은 예외는 모두 500 INTERNAL_SERVER_ERROR로 처리
     */
    @ExceptionHandler(Throwable.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Mono<ErrorResponse> handleAll(Throwable ex,
                                         ServerWebExchange exchange) {
        log.error("[Unhandled Error]", ex);
        // ① 사용자 정의 ErrorReason이 따로 없으므로, 임시로 “UNKNOWN_SERVER_ERROR” 포맷을 사용
        ErrorResponse body = ErrorResponse.from(
                ErrorReason.of(500, "UNKNOWN_ERROR", "서버 내부 오류가 발생했습니다.")
        );
        return Mono.just(body);
    }
}