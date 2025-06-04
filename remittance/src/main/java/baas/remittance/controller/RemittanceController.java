package baas.remittance.controller;

import baas.common.response.SuccessResponse;
import baas.remittance.dto.request.RemittanceRequestDto;
import baas.remittance.dto.response.RemittanceResponseDto;
import baas.remittance.global.exception.RemittanceException;
import baas.remittance.service.RemittanceTxService;
import baas.remittance.service.command.RemittanceCommand;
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

    private final RemittanceTxService remittanceTxService;

    public RemittanceController(RemittanceTxService remittanceTxService) {
        this.remittanceTxService = remittanceTxService;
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
        // 1) RemittanceCommand로 변환 (transactionId가 DTO에 이미 들어있으므로 바로 사용)
        RemittanceCommand cmd = new RemittanceCommand(
                request.transactionId(),
                request.fromAccountNumber(),
                request.toAccountNumber(),
                request.amount(),
                request.currency(),
                request.description()
        );

        // 2) Saga 시작 (PENDING 상태 저장 + Kafka 이벤트 발행)
        remittanceTxService.remit(cmd);

        // 3) HTTP 201 반환 (body로는 transactionId와 timestamp 정도만 간단히 넘겨도 무방)
        RemittanceResponseDto dto = RemittanceResponseDto.builder()
                .transactionId(cmd.transactionId())
                .transferredAt(java.time.Instant.now().toString())
                .build();

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(SuccessResponse.onSuccess(201, dto));
    }
}
