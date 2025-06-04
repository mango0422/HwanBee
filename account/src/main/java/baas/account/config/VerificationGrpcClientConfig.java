package baas.account.config;

import baas.grpc.account.verification.VerificationTransferServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * VerificationTransferService에 대한 gRPC 클라이언트 설정 클래스
 * - 인증 송금 관련 gRPC 호출을 위해 채널과 Stub을 Bean으로 등록
 */
@Configuration
public class VerificationGrpcClientConfig {

	// gRPC 채널 인스턴스 (애플리케이션 종료 시 안전하게 종료하기 위해 필드로 선언)
	private ManagedChannel verificationChannel;


	/**
	 * 인증 송금 gRPC 서버에 연결할 채널 생성
	 * @param host verification gRPC 서버의 호스트명 (application.yml에서 주입)
	 * @param port verification gRPC 서버의 포트번호
	 * @return gRPC 채널
	 */
	@Bean
	public ManagedChannel verificationChannel(
		@Value("${spring.grpc.verification.host}") String host,
		@Value("${spring.grpc.verification.port}") int port) {
		System.out.println("Connecting to Verification gRPC server at " + host + ":" + port);
		this.verificationChannel = ManagedChannelBuilder
			.forAddress(host, port)
			.usePlaintext() // 개발 환경에서는 평문 사용, 운영에서는 TLS 전환 권장
			.build();
		return this.verificationChannel;
	}

	/**
	 * 인증 송금 서비스용 Blocking Stub Bean 등록
	 * - 이 Stub을 통해 gRPC 서버의 메서드 호출 가능
	 * @param verificationChannel 위에서 생성한 gRPC 채널
	 * @return VerificationTransferServiceBlockingStub
	 */
	@Bean
	public VerificationTransferServiceGrpc.VerificationTransferServiceBlockingStub verificationTransferBlockingStub(
		ManagedChannel verificationChannel) {
		return VerificationTransferServiceGrpc.newBlockingStub(verificationChannel);
	}

	/**
	 * 애플리케이션 종료 시 gRPC 채널 안전 종료
	 * - 리소스 누수 방지
	 */
	@PreDestroy
	public void shutdownVerificationChannel() {
		try {
			if (verificationChannel != null && !verificationChannel.isShutdown()) {
				verificationChannel.shutdown().awaitTermination(3, TimeUnit.SECONDS);
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt(); // 현재 스레드 인터럽트 플래그 복원
		}
	}
}

