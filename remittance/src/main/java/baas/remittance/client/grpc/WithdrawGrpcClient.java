package baas.remittance.client.grpc;

import baas.grpc.account.withdrawal.*;
import baas.remittance.global.exception.GrpcClientErrorHandler;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Duration;

import static baas.remittance.client.grpc.GrpcClientHelper.toMinorUnit;
import static java.util.concurrent.TimeUnit.SECONDS;

@Component
@RequiredArgsConstructor
@Slf4j
public class WithdrawGrpcClient {
    private final WithdrawServiceGrpc.WithdrawServiceFutureStub stub;

    public WithdrawResponse withdraw(String txId, String fromAccount, BigDecimal amount){
        // amount 값을 100을 곱해서 int64로 변환
        long amountInt = toMinorUnit(amount);
        var req = WithdrawRequest.newBuilder()
                .setTransactionId(txId)
                .setAccountNumber(fromAccount)
                .setAmount(amountInt)
                .build();

        // gRPC 호출
        log.info("[WithdrawGrpcClient] Sending WithdrawRequest: txId={}", txId);

        return GrpcClientHelper.unarySync(
                () -> stub.withDeadlineAfter(3, SECONDS).withdraw(req),
                WithdrawResponse::getSuccess,
                e -> e instanceof StatusRuntimeException sre
                        ? GrpcClientErrorHandler.map(sre, true)   // true → Withdraw 에러
                        : e,
                Duration.ofSeconds(3),
                2 , "withdraw"  // gRPC 메서드 이름
        );
    }

    public Mono<CompensateWithdrawResponse> compensate(String txId, String from, BigDecimal amount) {
        var req = CompensateWithdrawRequest.newBuilder()
                .setTransactionId(txId)
                .setAccountNumber(from)
                .setAmount(GrpcClientHelper.toMinorUnit(amount))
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
