package baas.remittance.client.grpc;

import baas.grpc.account.deposit.*;
import baas.remittance.global.exception.GrpcClientErrorHandler;
import baas.remittance.service.event.RemittanceEvent;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static baas.remittance.client.grpc.GrpcClientHelper.toMinorUnit;
import static java.util.concurrent.TimeUnit.SECONDS;

@Component
@RequiredArgsConstructor
@Slf4j
public class DepositGrpcClient {
    private final DepositServiceGrpc.DepositServiceFutureStub stub;

    public DepositResponse deposit(String txId, String toAccount, BigDecimal amount, String currency) {
        long amountInt = toMinorUnit(amount);


        var req = DepositRequest.newBuilder()
            .setTransactionId(txId)
            .setAccountNumber(toAccount)
            .setAmount(amountInt)
            .setPurpose("입금")
            .setRequesterSystem("MOBILE")
            .setRequestDatetime(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(LocalDateTime.now()))
            .setCurrency(currency)
            .build();

        log.info("[DepositGrpcClient] Sending DepositRequest: txId={}", txId);

        try {
            // ListenableFuture를 동기적으로 처리
            var future = stub
                .withDeadlineAfter(60, SECONDS)  // 타임아웃 60초로 증가
                .deposit(req);

            DepositResponse response = future.get(60, TimeUnit.SECONDS);

            log.info("[DepositGrpcClient] Response: txId={}, success={}, message={}, processedAt={}",
                txId, response.getSuccess(), response.getResultMessage(), response.getProcessedAt());

            if (!response.getSuccess()) {
                throw new IllegalStateException("입금 처리 실패: " + response.getResultMessage());
            }

            return response;

        } catch (TimeoutException e) {
            throw new IllegalStateException("입금 서버 응답 지연 (60초 초과)", e);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof StatusRuntimeException sre) {
                log.error("[DepositGrpcClient] gRPC error for txId={}: {}", txId, sre.getStatus());

                if (sre.getStatus().getCode() == Status.Code.DEADLINE_EXCEEDED) {
                    throw new IllegalStateException("입금 서버 응답 지연", sre);
                } else if (sre.getStatus().getCode() == Status.Code.UNAVAILABLE) {
                    throw new IllegalStateException("입금 서버에 연결할 수 없습니다", sre);
                }

                throw new IllegalStateException("입금 처리 중 오류: " + sre.getStatus().getDescription(), sre);
            }
            throw new IllegalStateException("입금 처리 중 예상치 못한 오류", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("입금 처리가 중단되었습니다", e);
        }
    }

    // 보상 트랜잭션은 기존 GrpcClientHelper 방식 유지 (비동기)
    public Mono<CompensateDepositResponse> compensate(RemittanceEvent e) {
        var req = CompensateDepositRequest.newBuilder()
            .setTransactionId(e.sagaId())
            .setAccountNumber(e.toAccount())
            .setAmount(toMinorUnit(e.amount()))
            .setPurpose("입금 보상")
            .setRequesterSystem("MOBILE")
            .setRequestDatetime(DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(LocalDateTime.now()))
            .setCurrency(e.currency())
            .build();

        return GrpcClientHelper.unary(
            () -> stub.withDeadlineAfter(30, SECONDS).compensateDeposit(req),  // 타임아웃 30초로 증가
            CompensateDepositResponse::getSuccess,
            this::mapError,
            Duration.ofSeconds(30),  // Duration도 30초로 증가
            2,
            "compensateDeposit"  // 메서드명 명확히
        );
    }

    private Throwable mapError(Throwable t) {
        return t instanceof StatusRuntimeException sre
            ? GrpcClientErrorHandler.map(sre, false)
            : t;
    }


}
