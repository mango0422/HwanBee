package baas.remittance.controller;

import baas.common.response.SuccessResponse;
import baas.remittance.dto.RemittanceRequestDto;
import baas.remittance.dto.RemittanceResponseDto;
import baas.remittance.entity.RemittanceTransaction;
import baas.remittance.service.RemittanceService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/remittance")
@Validated
public class RemittanceController {

    private final RemittanceService remittanceService;

    public RemittanceController(RemittanceService remittanceService) {
        this.remittanceService = remittanceService;
    }

    @PostMapping
    public ResponseEntity<SuccessResponse<RemittanceResponseDto>> createRemittance(
            @Valid @RequestBody RemittanceRequestDto request) {
        RemittanceTransaction tx = remittanceService.createTransaction(request);

        RemittanceResponseDto dto = RemittanceResponseDto.of(tx);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(SuccessResponse.onSuccess(201, dto));
    }
}
