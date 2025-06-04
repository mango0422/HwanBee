package baas.deposit.util;

import static baas.deposit.grpc.exception.ErrorMessages.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

import baas.deposit.grpc.exception.ErrorMessages;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * 금액 변환 유틸리티
 * BigDecimal ↔ gRPC Long (소수점 2자리) 변환
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AmountConverter {

	private static final int SCALE = 2; // 소수점 2자리
	private static final BigDecimal MULTIPLIER = BigDecimal.valueOf(100); // 10^2
	private static final BigDecimal DIVISOR = BigDecimal.valueOf(100);

	/**
	 * BigDecimal을 gRPC Long으로 변환
	 * 예: 123.45 → 12345L
	 *
	 * @param amount BigDecimal 금액 (null 허용하지 않음)
	 * @return gRPC에서 사용할 Long 값
	 * @throws IllegalArgumentException amount가 null이거나 음수인 경우
	 */
	public static Long toGrpcAmount(BigDecimal amount) {
		validateAmount(amount);

		try {
			return amount.setScale(SCALE, RoundingMode.HALF_UP)
				.multiply(MULTIPLIER)
				.longValueExact();
		} catch (ArithmeticException e) {
			throw new IllegalArgumentException(ErrorMessages.AMOUNT_TOO_PRECISE);
		}
	}

	/**
	 * gRPC Long을 BigDecimal로 변환
	 * 예: 12345L → 123.45
	 *
	 * @param grpcAmount gRPC Long 값
	 * @return BigDecimal 금액 (소수점 2자리)
	 * @throws IllegalArgumentException grpcAmount가 null이거나 음수인 경우
	 */
	public static BigDecimal fromGrpcAmount(Long grpcAmount) {
		if (grpcAmount == null) {
			throw new IllegalArgumentException(AMOUNT_MUST_BE_NOT_NULL);
		}

		if (grpcAmount < 0) {
			throw new IllegalArgumentException(AMOUNT_MUST_BE_POSITIVE);
		}

		return BigDecimal.valueOf(grpcAmount)
			.divide(DIVISOR, SCALE, RoundingMode.HALF_UP);
	}

	/**
	 * BigDecimal 금액 검증
	 */
	private static void validateAmount(BigDecimal amount) {
		if (amount == null) {
			throw new IllegalArgumentException(AMOUNT_MUST_BE_NOT_NULL);
		}

		if (amount.compareTo(BigDecimal.ZERO) < 0) {
			throw new IllegalArgumentException(AMOUNT_MUST_BE_POSITIVE);
		}

		// 최대 금액 체크 (Long.MAX_VALUE / 100)
		BigDecimal maxAmount = BigDecimal.valueOf(Long.MAX_VALUE).divide(MULTIPLIER);
		if (amount.compareTo(maxAmount) > 0) {
			throw new IllegalArgumentException(AMOUNT_TOO_LARGE);
		}
	}

	/**
	 * 안전한 변환 - 예외 대신 Optional 반환
	 */
	public static Optional<Long> tryToGrpcAmount(BigDecimal amount) {
		try {
			return Optional.of(toGrpcAmount(amount));
		} catch (IllegalArgumentException e) {
			return Optional.empty();
		}
	}

	/**
	 * 안전한 변환 - 예외 대신 Optional 반환
	 */
	public static java.util.Optional<BigDecimal> tryFromGrpcAmount(Long grpcAmount) {
		try {
			return java.util.Optional.of(fromGrpcAmount(grpcAmount));
		} catch (IllegalArgumentException e) {
			return java.util.Optional.empty();
		}
	}
}

