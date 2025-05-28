package baas.remittance.controller;

import baas.common.response.SuccessResponse;
import baas.remittance.dto.request.RemittanceRequestDto;
import baas.remittance.dto.response.RemittanceResponseDto;
import baas.remittance.entity.RemittanceTransaction;
import baas.remittance.global.exception.RemittanceException;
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

    /**
     * 송금 요청을 처리합니다.
     *
     * @param request 송금 요청 본문
     * @return 송금 응답 정보
     * @throws RemittanceException 계좌 없음, 중복 요청, 출금 실패 등
     */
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
