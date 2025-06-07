package baas.remittance.client.grpc;

import baas.grpc.account.withdrawal.*;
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
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static baas.remittance.client.grpc.GrpcClientHelper.toMinorUnit;
import static java.util.concurrent.TimeUnit.SECONDS;

import com.google.common.util.concurrent.ListenableFuture;

@Component
@RequiredArgsConstructor
@Slf4j
public class WithdrawGrpcClient {
    private final WithdrawServiceGrpc.WithdrawServiceFutureStub stub;

    public WithdrawResponse withdraw(String txId, String fromAccount, BigDecimal amount, String currency) {
        // amount 값을 100을 곱해서 int64로 변환
        long amountInt = toMinorUnit(amount);
        var req = WithdrawRequest.newBuilder()
                .setTransactionId(txId)
                .setAccountNumber(fromAccount)
                .setAmount(amountInt)
                .setPurpose("출금")  // 출금 목적 설정
                .setRequesterSystem("MOBILE")  // 요청 시스템 설정
                .setRequestDatetime(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(LocalDateTime.now()))
                .setCurrency(currency)  // 통화 코드 설정
                .build();

        // gRPC 호출
        log.info("[WithdrawGrpcClient] Sending WithdrawRequest: txId={}", txId);

        try {
            // ListenableFuture를 동기적으로 기다리기
            ListenableFuture<WithdrawResponse> future = stub
                .withDeadlineAfter(60, SECONDS)
                .withdraw(req);

            WithdrawResponse response = future.get(60, TimeUnit.SECONDS);  // ← 핵심!

            log.info("[WithdrawGrpcClient] Response: txId={}, success={}, message={}, processedAt={}",
                txId, response.getSuccess(), response.getResultMessage(), response.getProcessedAt());

            if (!response.getSuccess()) {
                throw new IllegalStateException("출금 처리 실패: " + response.getResultMessage());
            }

            return response;

        } catch (TimeoutException e) {
            throw new IllegalStateException("출금 서버 응답 지연 (60초 초과)", e);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof StatusRuntimeException sre) {
                log.error("[WithdrawGrpcClient] gRPC error for txId={}: {}", txId, sre.getStatus());

                if (sre.getStatus().getCode() == Status.Code.UNAVAILABLE) {
                    throw new IllegalStateException("출금 서버에 연결할 수 없습니다", sre);
                }
                throw new IllegalStateException("출금 처리 중 오류: " + sre.getStatus().getDescription(), sre);
            }
            throw new IllegalStateException("출금 처리 중 예상치 못한 오류", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("출금 처리가 중단되었습니다", e);
        }
    }

    public Mono<CompensateWithdrawResponse> compensate(RemittanceEvent e) {
        var req = CompensateWithdrawRequest.newBuilder()
            .setTransactionId(e.sagaId())
            .setAccountNumber(e.toAccount())
            .setAmount(toMinorUnit(e.amount()))
            .setPurpose("출금 보상")
            .setRequesterSystem("MOBILE")
            .setRequestDatetime(DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(LocalDateTime.now()))
            .setCurrency(e.currency())
            .build();

        return GrpcClientHelper.unary(
                () -> stub.withDeadlineAfter(3, SECONDS).compensateWithdraw(req),   // ★ proto 이름 유의
                CompensateWithdrawResponse::getSuccess,
                this::mapError,
                Duration.ofSeconds(3), 2, "withdraw");
    }

    private Throwable mapError(Throwable t) {
        return t instanceof StatusRuntimeException sre
                ? GrpcClientErrorHandler.map(sre, true)
                : t;
    }
}
