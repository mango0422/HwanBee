package baas.account.config;



import static baas.accountdomain.entity.common.CurrencyCode.*;

import java.math.BigDecimal;
import java.util.Map;

import baas.accountdomain.entity.common.CurrencyCode;
import baas.accountdomain.global.exception.currency.CurrencyNotSupportedException;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "verification.transfer")
public class VerificationTransferProperties {

	private Security security;
	private Timeout timeout;
	private BankAccounts bankAccounts;

	// yml에서 매핑되는 필드
	private Map<String, BigDecimal> minimumAmounts;

	// 메모 템플릿
	private final String memoTemplate = "HBB-%s";

	/**
	 * 통화별 최소 송금 금액 반환
	 */
	public BigDecimal getMinimumAmount(String currencyCode) {
		BigDecimal minimum = minimumAmounts.get(currencyCode.toUpperCase());
		if (minimum == null) {
			throw new CurrencyNotSupportedException();
		}
		return minimum;
	}

	/**
	 * 통화별 송금 계좌 반환
	 * @param currencyCode 송금할 통화 코드
	 * @return 해당 통화의 송금 계좌
	 */
	public String getFromAccount(CurrencyCode currencyCode) {
		if (currencyCode == CurrencyCode.KRW) {
			return bankAccounts.getKrwFromAccount();
		}
		String account = bankAccounts.getFcyFromAccounts().get(currencyCode.name());
		if (account == null) {
			throw new IllegalArgumentException("외화 송금 계좌가 설정되지 않았습니다: " + currencyCode);
		}
		return account;
	}
	/**
	 * 인증 메모 생성
	 * @param verificationCode 인증 코드
	 * @return 생성된 메모 문자열
	 */
	public String createMemo(String verificationCode) {
		return String.format(memoTemplate, verificationCode);
	}

	/**
	 * 하루 최대 인증 시도 횟수 반환
	 * @return 최대 인증 시도 횟수, 설정이 없으면 기본값 3
	 */
	public int getMaxDailyAttempts() {
		if (security == null || security.getMaxDailyAttempts() <= 0) {
			return 3; // 기본값
		}
		return security.getMaxDailyAttempts();
	}

	@Getter
	@Setter
	public static class Security {
		private int maxDailyAttempts;
		private int maxAttemptsPerTransaction;
		private boolean enableIpBasedLimit;
		private int maxAttemptsPerIp;
	}

	@Getter
	@Setter
	public static class Timeout {
		private int verificationTimeoutMinutes;
		private int grpcTimeoutSeconds;
	}

	@Getter
	@Setter
	public static class BankAccounts {
		private String krwFromAccount;
		private Map<String, String> fcyFromAccounts;
	}
}

