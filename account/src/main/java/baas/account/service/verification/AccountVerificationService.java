package baas.account.service.verification;

import baas.accountdomain.entity.product.ProductType;

/**
 * 계좌 인증 전략 인터페이스
 * 국내 계좌와 외화 계좌의 서로 다른 처리 로직을 추상화
 */
public interface AccountVerificationService {

	/**
	 * 계좌 존재 여부 확인
	 * @param accountNumber 계좌번호
	 * @param currencyCode 통화코드
	 * @return 계좌 존재 여부
	 */
	boolean validateAccountExists(String accountNumber, String currencyCode);

	/**
	 * 1원 송금 실행
	 * @param accountNumber 계좌번호
	 * @param currencyCode 통화코드
	 * @param verificationCode 인증코드
	 * @return 거래 ID
	 */
	String sendVerificationAmount(String accountNumber, String currencyCode, String verificationCode);

	/**
	 * 지원하는 계좌 타입 반환
	 * @return 계좌 타입 (DOMESTIC 또는 FOREIGN)
	 */
	ProductType getSupportedAccountType();
}
