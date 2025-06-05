package baas.remittance.controller;

import baas.common.response.SuccessResponse;
import baas.remittance.dto.request.RemittanceRequestDto;
import baas.remittance.dto.response.RemittanceResponseDto;
import baas.remittance.global.exception.RemittanceException;
import baas.remittance.service.DistributedIdGenerator;
import baas.remittance.service.RemittanceTxService;
import baas.remittance.service.command.RemittanceCommand;
import jakarta.validation.Valid;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Instant;

@RestController
@RequestMapping("/api/remittance")
@Validated
public class RemittanceController {

    private final RemittanceTxService remittanceTxService;
    private final DistributedIdGenerator txIdGenerator;

    public RemittanceController(RemittanceTxService remittanceTxService, DistributedIdGenerator txIdGenerator) {
        this.remittanceTxService = remittanceTxService;
        this.txIdGenerator = txIdGenerator;
    }

    /**
     * WebFlux 기반의 반응형(Rx) 컨트롤러입니다.
     * - 요청 본문을 Mono<RemittanceRequestDto> 형태로 받고,
     *   ID를 내부에서 생성하여 비즈니스 로직에 넘깁니다.
     */
    @PostMapping
    public Mono<SuccessResponse<RemittanceResponseDto>> createRemittance(
            @Valid @RequestBody Mono<RemittanceRequestDto> requestMono) {
        return requestMono
                .flatMap(request -> {
                    // 1) 분산 시퀀스로 transactionId 생성 ("DEP" prefix)
                    String txId = txIdGenerator.generateTxId("REM");

                    // 2) RemittanceCommand 생성
                    RemittanceCommand cmd = new RemittanceCommand(
                            txId,
                            request.transactionId(),
                            request.fromAccountNumber(),
                            request.toAccountNumber(),
                            request.amount(),
                            request.currency(),
                            request.description()
                    );

                    // 3) 블로킹(remit) 호출을 boundedElastic 스케줄러로 옮김
                    return Mono.fromCallable(() -> {
                                // 동기 메서드 호출: JPA + Kafka 트랜잭션. 이 코드는 다른 스레드(boundedElastic)에서 실행됨
                                remittanceTxService.remit(cmd);
                                return cmd.transactionId();
                            })
                            .subscribeOn(Schedulers.boundedElastic())
                            .map(generatedTxId -> {
                                // 4) 서비스가 성공적으로 끝난 후 응답 DTO 생성
                                RemittanceResponseDto dto = RemittanceResponseDto.of(
                                        generatedTxId,
                                        Instant.now().toString()
                                );
                                return SuccessResponse.onSuccess(201, dto);
                            });
                })
                // Validation 에러(예: RequestBody 유효성 실패)시 적절한 HTTP 400 예외로 변환
                .onErrorMap(ServerWebInputException.class, e ->
                        new RemittanceException.BadRequestException("잘못된 요청 형식입니다.", e)
                );
    }
}
