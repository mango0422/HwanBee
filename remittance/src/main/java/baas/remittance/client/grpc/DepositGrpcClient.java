package baas.remittance.client.grpc;

import baas.grpc.account.deposit.DepositRequest;
import baas.grpc.account.deposit.DepositResponse;
import baas.grpc.account.deposit.DepositServiceGrpc;
import baas.remittance.global.exception.GrpcClientErrorHandler;
import baas.remittance.global.exception.RemittanceException;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class DepositGrpcClient {
    private final DepositServiceGrpc.DepositServiceBlockingStub stub;

    public DepositResponse deposit(String txId, String toAccount, BigDecimal amount) {
        long amountInt = amount.multiply(BigDecimal.valueOf(100)).longValue();
        var req = DepositRequest.newBuilder()
                .setTransactionId(txId)
                .setAccountNumber(toAccount)
                .setAmount(amountInt)
                .build();

        // gRPC 호출
        try{
            log.info("[DepositGrpcClient] Sending DepositRequest: txId={}", txId);
            DepositResponse resp = stub.deposit(req);
            log.info("[DepositGrpcClient] Received DepositResponse: txId={}, success={}", txId, resp.getSuccess());
            if (!resp.getSuccess()) {
                throw new RemittanceException.DuplicateTransactionException();
            }
            return resp;
        } catch (StatusRuntimeException e) {
            log.error("[DepositGrpcClient] gRPC 호출 실패: txId={}, toAccount={}, error={}", txId, toAccount, e.getMessage(), e);
            throw GrpcClientErrorHandler.map(e, true);
        }
    }
}
