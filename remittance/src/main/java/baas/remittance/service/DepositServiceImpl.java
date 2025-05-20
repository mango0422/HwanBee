package baas.remittance.service;

import baas.grpc.account.deposit.DepositRequest;
import baas.grpc.account.deposit.DepositResponse;
import baas.grpc.account.deposit.DepositServiceGrpc;
import io.grpc.stub.StreamObserver;
import org.springframework.stereotype.Service;

@Service
public class DepositServiceImpl extends DepositServiceGrpc.DepositServiceImplBase {

    @Override
    public void deposit(DepositRequest req, StreamObserver<DepositResponse> respObserver) {
        // 1) 비즈니스 로직: idempotency, DB 업데이트 등
        boolean success = performDeposit(req);

        // 2) gRPC 응답 빌드
        DepositResponse resp = DepositResponse.newBuilder()
                .setSuccess(success)
                .setTransactionId(req.getTransactionId())
                .setResultMessage(success ? "입금 성공" : "입금 실패")
                .setProcessedAt(java.time.Instant.now().toString())
                .build();

        // 3) 응답 전송
        respObserver.onNext(resp);
        respObserver.onCompleted();
    }

    private boolean performDeposit(DepositRequest req) {
        // TODO: 실제 DB 트랜잭션 처리 - 입금 요청을 처리하고 성공 여부를 반환
        return true;
    }
}
