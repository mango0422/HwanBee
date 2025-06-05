package baas.remittance.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.linecorp.armeria.common.HttpResponse;
import com.linecorp.armeria.common.HttpStatus;
import com.linecorp.armeria.common.MediaType;
import com.linecorp.armeria.server.ServerBuilder;
import com.linecorp.armeria.server.docs.DocService;
import com.linecorp.armeria.server.grpc.GrpcService;
import com.linecorp.armeria.server.logging.AccessLogWriter;
import com.linecorp.armeria.server.logging.LoggingService;
import com.linecorp.armeria.server.metric.PrometheusExpositionService;
import com.linecorp.armeria.spring.ArmeriaServerConfigurator;

import baas.remittance.server.grpc.exception.GrpcExceptionMapper;
import baas.remittance.server.grpc.service.VerificationTransferServiceImpl;
import io.prometheus.client.CollectorRegistry;
import io.prometheus.client.hotspot.DefaultExports;
import lombok.extern.slf4j.Slf4j;

/**
 * Armeria 서버 설정 클래스
 * gRPC 서비스를 Armeria 서버에 등록하고 부가 기능을 설정합니다.
 */
@Slf4j
@Configuration
public class ArmeriaServerConfig {

	/**
	 * Prometheus 기본 메트릭을 초기화합니다.
	 */
	@Bean("armeriaCollectorRegistry")  // 이름 변경
	public CollectorRegistry prometheusRegistry() {
		// JVM 메트릭 등록을 위한 기본 설정 활성화
		DefaultExports.initialize();
		return CollectorRegistry.defaultRegistry;
	}

	/**
	 * gRPC 예외 매퍼를 생성합니다.
	 * 모든 gRPC 서비스의 예외를 전역적으로 처리합니다.
	 */
	@Bean
	public GrpcExceptionMapper grpcExceptionMapper() {
		return new GrpcExceptionMapper();
	}

	/**
	 * Armeria 서버 구성자를 생성합니다.
	 */
	@Bean
	public ArmeriaServerConfigurator armeriaServerConfigurator(
		VerificationTransferServiceImpl verificationTransferService,
		@Qualifier("armeriaCollectorRegistry") CollectorRegistry registry) {  // Qualifier 추가
		return serverBuilder -> configureServer(serverBuilder, verificationTransferService, registry);
	}

	/**
	 * Armeria 서버를 구성합니다.
	 *
	 * @param sb Armeria 서버 빌더
	 * @param verificationTransferService 0원 송금 서비스 구현체
	 * @param registry Prometheus 메트릭 레지스트리
	 */
	private void configureServer(
		ServerBuilder sb,
		VerificationTransferServiceImpl verificationTransferService,
		CollectorRegistry registry) {

		// 접근 로그 설정
		sb.accessLogWriter(AccessLogWriter.combined(), false);

		// 요청/응답 로깅 데코레이터 추가
		sb.decorator(LoggingService.newDecorator());

		// gRPC 서비스 등록 (전역 예외 처리 포함)
		sb.service(GrpcService.builder()
			.addService(verificationTransferService)
			.enableUnframedRequests(true) // HTTP/JSON 요청도 허용
			.exceptionMapping(GrpcExceptionMapper::mapException) // 4개 파라미터 메서드 참조
			.build());

		// API 문서 서비스 추가 (경로: /docs)
		sb.serviceUnder("/docs", DocService.builder().build());

		// Prometheus 메트릭 엔드포인트 추가 (/metrics)
		sb.service("/metrics", PrometheusExpositionService.of(registry));

		log.info("Armeria gRPC 서버가 포트 9090에서 시작됩니다. Prometheus 메트릭은 /metrics에서 제공됩니다.");
		log.info("gRPC 전역 예외 처리가 활성화되었습니다.");
	}

	// 헬스체크 엔드포인트 설정
	@Bean
	public ArmeriaServerConfigurator healthCheckConfigurator() {
		return sb -> sb.service("/health", (ctx, req) -> {
			return HttpResponse.of(HttpStatus.OK, MediaType.PLAIN_TEXT_UTF_8, "OK");
		});
	}
}
