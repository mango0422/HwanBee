package baas.remittance.client.grpc;

import baas.grpc.account.withdrawal.WithdrawRequest;
import baas.grpc.account.withdrawal.WithdrawResponse;
import baas.grpc.account.withdrawal.WithdrawServiceGrpc;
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
public class WithdrawGrpcClient {
    private final WithdrawServiceGrpc.WithdrawServiceBlockingStub stub;

    public WithdrawResponse withdraw(String txId, String fromAccount, BigDecimal amount){
        // amount 값을 100을 곱해서 int64로 변환
        long amountInt = amount.multiply(BigDecimal.valueOf(100)).longValue();
        var req = WithdrawRequest.newBuilder()
                .setTransactionId(txId)
                .setAccountNumber(fromAccount)
                .setAmount(amountInt)
                .build();

        // gRPC 호출
        try{
            log.info("[WithdrawGrpcClient] Sending WithdrawRequest: txId={}", txId);
            WithdrawResponse resp = stub.withdraw(req);
            log.info("[WithdrawGrpcClient] Received WithdrawResponse: txId={}, success={}", txId, resp.getSuccess());
            if (!resp.getSuccess()) {
                throw new RemittanceException.DuplicateTransactionException();
            }
            return resp;
        } catch (StatusRuntimeException e){
            log.error("[WithdrawGrpcClient] gRPC 호출 실패: txId={}, account={}, error={}", txId, fromAccount, e.getMessage(), e);
            throw GrpcClientErrorHandler.map(e, true);
        }
    }
}
