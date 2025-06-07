package baas.remittance.controller;

import baas.common.response.SuccessResponse;
import baas.remittance.dto.request.RemittanceHistoryReqDto;
import baas.remittance.dto.request.RemittanceRequestDto;
import baas.remittance.dto.response.RemittanceHistoryResDto;
import baas.remittance.dto.response.RemittanceResponseDto;
import baas.remittance.global.exception.RemittanceException;
import baas.remittance.service.DistributedIdGenerator;
import baas.remittance.service.RemittanceQueryService;
import baas.remittance.service.RemittanceTxService;
import baas.remittance.service.command.RemittanceCommand;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/remittance")
@Validated
@RequiredArgsConstructor
public class RemittanceController {

    private final RemittanceTxService remittanceTxService;
    private final DistributedIdGenerator txIdGenerator;
    private final RemittanceQueryService remittanceQueryService;


    @PostMapping("/history")
    public List<RemittanceHistoryResDto> getRemittanceHistory(
        @RequestBody RemittanceHistoryReqDto request
    ) {
        return remittanceQueryService.getHistory(request);
    }



    /**
     * WebFlux 기반의 반응형(Rx) 컨트롤러입니다.
     * - TODO 요청 본문을 Mono<RemittanceRequestDto> 형태로 받고,
     *   ID를 내부에서 생성하여 비즈니스 로직에 넘깁니다.
     */
    @PostMapping
    public ResponseEntity<SuccessResponse<RemittanceResponseDto>> createRemittance(
        @Valid @RequestBody RemittanceRequestDto request) {

        // 1) 분산 시퀀스로 transactionId 생성 ("REM" prefix)
        String txId = txIdGenerator.generateTxId("REM");

        // 2) RemittanceCommand 생성
        RemittanceCommand cmd = new RemittanceCommand(
            txId,
            request.partnerTransactionId(),
            request.fromAccountNumber(),
            request.toAccountNumber(),
            request.amount(),
            request.currency(),
            request.description()
        );

        // 3) 서비스 호출 (비동기 방식)
        remittanceTxService.remit(cmd);

        // 4) 응답 생성
        RemittanceResponseDto dto = RemittanceResponseDto.of(txId, Instant.now().toString());
        return ResponseEntity.status(201).body(SuccessResponse.onSuccess(201, dto));
    }
    @PostMapping("/test")
    public ResponseEntity<SuccessResponse<RemittanceResponseDto>> createRemittance2(
        @Valid @RequestBody RemittanceRequestDto request) {

        // 1) 분산 시퀀스로 transactionId 생성 ("REM" prefix)
        String txId = txIdGenerator.generateTxId("REM");

        // 2) RemittanceCommand 생성
        RemittanceCommand cmd = new RemittanceCommand(
            txId,
            request.partnerTransactionId(),
            request.fromAccountNumber(),
            request.toAccountNumber(),
            request.amount(),
            request.currency(),
            request.description()
        );

        // 3) 서비스 호출 (동기 방식)
        remittanceTxService.remitSync(cmd);

        // 4) 응답 생성
        RemittanceResponseDto dto = RemittanceResponseDto.of(txId, Instant.now().toString());
        return ResponseEntity.status(201).body(SuccessResponse.onSuccess(201, dto));
    }



}
