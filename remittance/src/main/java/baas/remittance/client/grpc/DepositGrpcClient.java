package baas.remittance.client.grpc;

import baas.grpc.account.deposit.*;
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
public class DepositGrpcClient {
    private final DepositServiceGrpc.DepositServiceFutureStub stub;

    public DepositResponse deposit(String txId, String toAccount, BigDecimal amount) {
        long amountInt = toMinorUnit(amount);
        var req = DepositRequest.newBuilder()
                .setTransactionId(txId)
                .setAccountNumber(toAccount)
                .setAmount(amountInt)
                .build();

        // gRPC 호출
        log.info("[DepositGrpcClient] Sending DepositRequest: txId={}", txId);

        return GrpcClientHelper.unarySync(
                () -> stub.withDeadlineAfter(3, SECONDS).deposit(req),
                DepositResponse::getSuccess,
                e -> e instanceof StatusRuntimeException sre
                        ? GrpcClientErrorHandler.map(sre, false)  // false → Deposit 에러
                        : e,
                Duration.ofSeconds(3),
                2, "deposit" // gRPC 메서드 이름
        );
    }

    public Mono<CompensateDepositResponse> compensate(String txId, String to, BigDecimal amount) {
        var req = CompensateDepositRequest.newBuilder()
                .setTransactionId(txId)
                .setAccountNumber(to)
                .setAmount(toMinorUnit(amount))
                .build();

        return GrpcClientHelper.unary(
                () -> stub.withDeadlineAfter(3, SECONDS).compensateDeposit(req),
                CompensateDepositResponse::getSuccess,
                this::mapError,  // false → Deposit 에러
                Duration.ofSeconds(3), 2, "deposit");
    }

    private Throwable mapError(Throwable t) {
        return t instanceof StatusRuntimeException sre
                ? GrpcClientErrorHandler.map(sre, false)
                : t;
    }
}
