package baas.deposit.config;

import org.springframework.beans.factory.annotation.Value;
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
import com.linecorp.armeria.spring.ArmeriaServerConfigurator;
import com.linecorp.armeria.server.metric.PrometheusExpositionService;

import io.prometheus.client.CollectorRegistry;
import io.prometheus.client.hotspot.DefaultExports;

import baas.deposit.grpc.service.DepositServiceImpl;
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
	@Bean
	public CollectorRegistry prometheusRegistry() {
		// JVM 메트릭 등록을 위한 기본 설정 활성화
		DefaultExports.initialize();
		return CollectorRegistry.defaultRegistry;
	}

	/**
	 * Armeria 서버 구성자를 생성합니다.
	 *
	 * @param depositService gRPC로 노출할 입금 서비스 구현체
	 * @param registry Prometheus 메트릭 레지스트리
	 * @return Armeria 서버 구성자
	 */
	@Bean
	public ArmeriaServerConfigurator armeriaServerConfigurator(DepositServiceImpl depositService, CollectorRegistry registry) {
		return serverBuilder -> configureServer(serverBuilder, depositService, registry);
	}

	/**
	 * Armeria 서버를 구성합니다.
	 *
	 * @param sb Armeria 서버 빌더
	 * @param depositService 입금 서비스 구현체
	 * @param registry Prometheus 메트릭 레지스트리
	 */
	private void configureServer(ServerBuilder sb, DepositServiceImpl depositService, CollectorRegistry registry) {

		// 접근 로그 설정
		sb.accessLogWriter(AccessLogWriter.combined(), false);

		// 요청/응답 로깅 데코레이터 추가
		sb.decorator(LoggingService.newDecorator());

		// gRPC 서비스 등록
		sb.service(GrpcService.builder()
			.addService(depositService)
			.enableUnframedRequests(true) // HTTP/JSON 요청도 허용
			.build());

		// API 문서 서비스 추가 (경로: /docs)
		sb.serviceUnder("/docs", DocService.builder().build());

		// Prometheus 메트릭 엔드포인트 추가 (/metrics)
		sb.service("/metrics", PrometheusExpositionService.of(registry));

		log.info("Armeria gRPC 서버가 포트 9090에서 시작됩니다. Prometheus 메트릭은 /metrics에서 제공됩니다.");
	}

	// 헬스체크 엔드포인트 설정
	@Bean
	public ArmeriaServerConfigurator healthCheckConfigurator() {
		return sb -> sb.service("/health", (ctx, req) -> {
			return HttpResponse.of(HttpStatus.OK, MediaType.PLAIN_TEXT_UTF_8, "OK");
		});
	}
}
