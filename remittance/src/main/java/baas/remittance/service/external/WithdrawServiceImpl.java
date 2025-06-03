package baas.remittance.service.external;

import baas.grpc.account.withdrawal.WithdrawRequest;
import baas.grpc.account.withdrawal.WithdrawResponse;
import baas.grpc.account.withdrawal.WithdrawServiceGrpc;
import io.grpc.stub.StreamObserver;
import org.springframework.stereotype.Service;

@Service
public class WithdrawServiceImpl extends WithdrawServiceGrpc.WithdrawServiceImplBase implements WithdrawService {

    @Override
    public void withdraw(WithdrawRequest req, StreamObserver<WithdrawResponse> respObserver) {
        // 1) 비즈니스 로직: idempotency, DB 업데이트 등
        boolean success = performWithdraw(req);

        // 2) gRPC 응답 빌드
        WithdrawResponse resp = WithdrawResponse.newBuilder()
                .setSuccess(success)
                .setTransactionId(req.getTransactionId())
                .setResultMessage(success ? "출금 성공" : "출금 실패")
                .setProcessedAt(java.time.Instant.now().toString())
                .build();
        // 3) 응답 전송
        respObserver.onNext(resp);
        respObserver.onCompleted();
    }

    private boolean performWithdraw(WithdrawRequest req) {
        // TODO: 실제 DB 트랜잭션 처리 - 출금 요청을 처리하고 성공 여부를 반환
        return true;
    }
}