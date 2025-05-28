package baas.remittance.global.exception;

import baas.remittance.dto.response.ErrorResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class RemittanceExceptionHandler {

    @ExceptionHandler(RemittanceException.class)
    public ResponseEntity<ErrorResponseDto> handleRemittanceError(RemittanceException ex) {
        return ResponseEntity
                .status(ex.getErrorReason().getStatus())
                .body(ErrorResponseDto.of(ex.getErrorReason()));
    }
}
