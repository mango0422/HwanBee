package baas.remittance.exception;

import baas.common.error.ErrorResponse;
import baas.remittance.error.RemittanceException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class RemittanceExceptionHandler {

    @ExceptionHandler(RemittanceException.class)
    public ResponseEntity<ErrorResponse> handleRemittanceError(RemittanceException ex) {
        return ResponseEntity
                .status(ex.getErrorReason().getStatus())
                .body(ErrorResponse.from(ex.getErrorReason()));
    }
}
