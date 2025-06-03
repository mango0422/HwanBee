package baas.remittance.service.external;

import baas.grpc.account.deposit.DepositRequest;
import baas.grpc.account.deposit.DepositResponse;
import io.grpc.stub.StreamObserver;

/**
 * 외부 시스템(예: 계좌 서비스)으로부터 입금 요청을 받아 처리하는 서비스의 인터페이스입니다.
 * 이 인터페이스는 'remittance' 서비스가 제공하는 gRPC 입금 API의 정의 역할을 합니다.
 */
public interface DepositService {

    /**
     * 입금 요청을 처리합니다.
     * 이 메서드는 gRPC DepositServiceGrpc.DepositServiceImplBase의 deposit 메서드와 동일한 시그니처를 가집니다.
     * @param request 입금 요청 데이터
     * @param responseObserver gRPC 응답을 전달할 StreamObserver
     */
    void deposit(DepositRequest request, StreamObserver<DepositResponse> responseObserver);

    // 필요하다면, 이 서비스가 외부로부터 받을 다른 입금 관련 오퍼레이션을 추가할 수 있습니다.
}