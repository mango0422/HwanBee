package baas.remittance.server.grpc.exception;

import com.linecorp.armeria.common.RequestContext;

import io.grpc.Metadata;
import io.grpc.Status;
import lombok.extern.slf4j.Slf4j;

/**
 * gRPC 예외 매핑 유틸리티 클래스
 * 예외를 적절한 gRPC Status로 변환합니다.
 */
@Slf4j
public class GrpcExceptionMapper {

	/**
	 * 예외를 gRPC Status로 매핑합니다. (4개 파라미터 버전)
	 */
	public static Status mapException(RequestContext ctx, Throwable cause, Metadata metadata) {
		// 요청 정보 로깅
		String methodName = "unknown";
		String remoteAddress = "unknown";

		if (ctx != null) {
			try {
				// 메서드 이름 추출 시도
				if (ctx.path() != null) {
					methodName = ctx.path();
				}
				// 원격 주소 추출
				if (ctx.remoteAddress() != null) {
					remoteAddress = ctx.remoteAddress().toString();
				}
			} catch (Exception e) {
				// 컨텍스트 정보 추출 실패 시에도 계속 진행
				log.debug("Failed to extract context information: {}", e.getMessage());
			}
		}

		log.error("gRPC Exception occurred - Method: {}, RemoteAddress: {}, Error: {}",
			methodName, remoteAddress, cause.getMessage());

		// 예외 타입별 상세 로깅
		if (isBusinessLogicException(cause)) {
			log.warn("Business logic error in {}: {}", methodName, cause.getMessage());
		} else {
			log.error("Unexpected error in {}: {}", methodName, cause.getMessage(), cause);
		}

		return mapExceptionToStatus(cause);
	}

	/**
	 * 예외를 gRPC Status로 매핑합니다. (1개 파라미터 버전)
	 */
	public static Status mapException(Throwable cause) {
		// 로깅
		logException(cause);

		return mapExceptionToStatus(cause);
	}

	/**
	 * 예외를 Status로 변환하는 핵심 로직
	 */
	private static Status mapExceptionToStatus(Throwable cause) {
		// 검증 실패 (잘못된 인자)
		if (cause instanceof IllegalArgumentException) {
			return Status.INVALID_ARGUMENT.withDescription(cause.getMessage());
		}

		// 상태 오류 (전제 조건 실패)
		if (cause instanceof IllegalStateException) {
			return Status.FAILED_PRECONDITION.withDescription(cause.getMessage());
		}

		// 권한 없음
		if (cause instanceof SecurityException) {
			return Status.PERMISSION_DENIED.withDescription("접근 권한이 없습니다");
		}

		// 지원하지 않는 기능
		if (cause instanceof UnsupportedOperationException) {
			return Status.UNIMPLEMENTED.withDescription("지원되지 않는 기능입니다");
		}

		// null pointer (필수 값 누락)
		if (cause instanceof NullPointerException) {
			return Status.INVALID_ARGUMENT.withDescription("필수 입력값이 누락되었습니다");
		}

		// 숫자 형식 오류
		if (cause instanceof NumberFormatException) {
			return Status.INVALID_ARGUMENT.withDescription("숫자 형식이 올바르지 않습니다: " + cause.getMessage());
		}

		// 타임아웃 관련 예외
		if (isTimeoutException(cause)) {
			return Status.DEADLINE_EXCEEDED.withDescription("요청 처리 시간이 초과되었습니다");
		}

		// 데이터베이스 관련 예외
		if (isDatabaseException(cause)) {
			return Status.INTERNAL.withDescription("데이터베이스 처리 중 오류가 발생했습니다");
		}

		// 네트워크 관련 예외
		if (isNetworkException(cause)) {
			return Status.UNAVAILABLE.withDescription("외부 서비스와의 통신에 실패했습니다");
		}

		// 기타 Runtime 예외
		if (cause instanceof RuntimeException) {
			return Status.INTERNAL.withDescription("내부 서버 오류가 발생했습니다");
		}

		// 일반 예외
		return Status.INTERNAL.withDescription("알 수 없는 오류가 발생했습니다");
	}

	/**
	 * 예외 로깅을 처리합니다.
	 */
	private static void logException(Throwable cause) {
		if (isBusinessLogicException(cause)) {
			log.warn("Business logic error: {}", cause.getMessage());
		} else {
			log.error("Unexpected error: {}", cause.getMessage(), cause);
		}
	}

	/**
	 * 비즈니스 로직 예외인지 확인합니다.
	 * 스택 트레이스를 출력하지 않아도 되는 예외들입니다.
	 */
	private static boolean isBusinessLogicException(Throwable cause) {
		return cause instanceof IllegalArgumentException ||
			cause instanceof IllegalStateException ||
			cause instanceof SecurityException ||
			cause instanceof UnsupportedOperationException ||
			cause instanceof NullPointerException ||
			cause instanceof NumberFormatException;
	}

	/**
	 * 타임아웃 관련 예외인지 확인합니다.
	 */
	private static boolean isTimeoutException(Throwable cause) {
		String className = cause.getClass().getSimpleName().toLowerCase();
		String message = cause.getMessage() != null ? cause.getMessage().toLowerCase() : "";

		return className.contains("timeout") ||
			className.contains("timedout") ||
			message.contains("timeout") ||
			message.contains("timed out");
	}

	/**
	 * 데이터베이스 관련 예외인지 확인합니다.
	 */
	private static boolean isDatabaseException(Throwable cause) {
		String className = cause.getClass().getSimpleName().toLowerCase();
		String packageName = cause.getClass().getPackage().getName().toLowerCase();

		return className.contains("sql") ||
			className.contains("database") ||
			className.contains("dataaccess") ||
			packageName.contains("sql") ||
			packageName.contains("database") ||
			packageName.contains("jdbc");
	}

	/**
	 * 네트워크 관련 예외인지 확인합니다.
	 */
	private static boolean isNetworkException(Throwable cause) {
		String className = cause.getClass().getSimpleName().toLowerCase();
		String packageName = cause.getClass().getPackage().getName().toLowerCase();

		return className.contains("connect") ||
			className.contains("socket") ||
			className.contains("network") ||
			packageName.contains("network") ||
			packageName.contains("http");
	}
}
