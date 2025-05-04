package baas.account.entity.account;

import baas.account.global.exception.currency.CurrencyNotSupportedException;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@Entity
@DiscriminatorValue("KRW_ACCOUNT")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class KrwAccount extends Account {

	/**
	 * KrwAccount 생성자
	 * @param builder KrwAccount 빌더 객체
	 */
	private KrwAccount(KrwAccountBuilder builder) {
		super(builder);

		// 원화 계좌는 KRW로 제한
		if (getCurrencyCode() != CurrencyCode.KRW) {
			throw new CurrencyNotSupportedException();
		}

		// 상품에서 KRW 수수료율 가져오기
		this.withdrawalFeeRate = getProduct().getFeeRateForCurrency(CurrencyCode.KRW);
	}

	/**
	 * KrwAccount 복사 생성자
	 * @param account 복사할 계좌 객체
	 */
	protected KrwAccount(Account account) {
		super(account);

		// 원화 계좌는 KRW로 제한
		if (getCurrencyCode() != CurrencyCode.KRW) {
			throw new CurrencyNotSupportedException();
		}

		// 상품에서 KRW 수수료율 가져오기
		this.withdrawalFeeRate = getProduct().getFeeRateForCurrency(CurrencyCode.KRW);
	}

	/**
	 * KrwAccount 전용 빌더 클래스
	 */
	public static class KrwAccountBuilder extends AccountBuilder<KrwAccountBuilder> {
		@Override
		protected KrwAccountBuilder self() {
			return this;
		}

		@Override
		public KrwAccount build() {
			return new KrwAccount(this);
		}
	}

	/**
	 * KrwAccount 생성을 위한 정적 팩토리 메서드
	 * @return KrwAccountBuilder 객체
	 */
	public static KrwAccountBuilder builder() {
		return new KrwAccountBuilder();
	}

}
