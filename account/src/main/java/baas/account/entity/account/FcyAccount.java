package baas.account.entity.account;

import baas.account.global.exception.currency.CurrencyNotSupportedException;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@Entity
@DiscriminatorValue("FCY_ACCOUNT")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FcyAccount extends Account {

	/**
	 * FcyAccount 생성자
	 * @param builder FcyAccount 빌더 객체
	 */
	private FcyAccount(FcyAccountBuilder builder) {
		super(builder);

		// 특화 검증 로직
		if (!getProduct().supportsCurrency(getCurrencyCode())) {
			throw new CurrencyNotSupportedException();
		}

		// 상품에서 해당 통화의 수수료율 가져오기
		this.withdrawalFeeRate = getProduct().getFeeRateForCurrency(getCurrencyCode());
	}

	/**
	 * FcyAccount 복사 생성자
	 * @param account 복사할 계좌 객체
	 */
	protected FcyAccount(Account account) {
		super(account);

		// 특화 검증 로직
		if (!getProduct().supportsCurrency(getCurrencyCode())) {
			throw new CurrencyNotSupportedException();
		}

		// 상품에서 해당 통화의 수수료율 가져오기
		this.withdrawalFeeRate = getProduct().getFeeRateForCurrency(getCurrencyCode());
	}

	/**
	 * FcyAccount 전용 빌더 클래스
	 */
	public static class FcyAccountBuilder extends AccountBuilder<FcyAccountBuilder> {
		@Override
		protected FcyAccountBuilder self() {
			return this;
		}

		@Override
		public FcyAccount build() {
			return new FcyAccount(this);
		}
	}

	/**
	 * FcyAccount 생성을 위한 정적 팩토리 메서드
	 * @return FcyAccountBuilder 객체
	 */
	public static FcyAccountBuilder builder() {
		return new FcyAccountBuilder();
	}
}
