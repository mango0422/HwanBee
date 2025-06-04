package baas.account.service.account;

import java.util.List;
/**
 * 계좌 소유권 확인 서비스
 */
public interface AccountOwnershipService {

	/**
	 * 사용자가 해당 계좌의 소유자인지 확인
	 *
	 * @param userId 사용자 ID
	 * @param accountNumber 계좌번호
	 * @param currencyCode 통화코드
	 * @return 소유권 확인 결과
	 */
	boolean validateAccountOwnership(Long userId, String accountNumber, String currencyCode);

	/**
	 * 사용자의 계좌 목록 조회 (소유권 확인용)
	 *
	 * @param userId 사용자 ID
	 * @param currencyCode 통화코드
	 * @return 계좌번호 목록
	 */
	List<String> getUserAccountNumbers(Long userId, String currencyCode);
}
