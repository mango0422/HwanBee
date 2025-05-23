package baas.account.service.account;

import org.springframework.stereotype.Service;

import baas.account.dto.request.AccountCreationReqDto;

import baas.accountdomain.entity.common.CurrencyCode;
import baas.accountdomain.entity.product.Product;
import baas.accountdomain.global.exception.account.AccountOwnershipMismatchException;
import baas.account.service.product.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccountValidationService {
	private final AccountRestrictionService restrictionService;
	private final AccountService accountService;
	private final FcyAccountService fcyAccountService;
	private final KrwAccountService krwAccountService;
	private final ProductService productService;

	/**
	 * 계좌 생성 요청 종합 유효성 검증
	 */
	public void validateAccountCreation(Long userId, AccountCreationReqDto request, Product product) {
		// 1. 사용자 계좌 생성 제한 검증
		restrictionService.checkRestriction(userId, request.openDate());

		// 2. 상품 정보 검증 (상품 ID가 제공된 경우)
		if (request.productCode() != null) {
			productService.validateProduct(product);
		}

		// 3. 특수 케이스 검증 (위험 요소)
		validateRiskFactors(userId, request);

		log.debug("계좌 생성 요청 유효성 검증 통과: userId={}", userId);
	}

	/**
	 * 계좌 생성 위험 요소 검증
	 */
	private void validateRiskFactors(Long userId, AccountCreationReqDto request) {
		// 제3자 대여 요청 또는 대출 목적 요청이 있는 경우 추가 검증
		if (Boolean.TRUE.equals(request.thirdPartyRequest()) ||
			Boolean.TRUE.equals(request.loanPurposeRequest())) {

			log.warn("계좌 생성 시 위험 요소 감지: userId={}, thirdPartyRequest={}, loanPurposeRequest={}",
				userId, request.thirdPartyRequest(), request.loanPurposeRequest());

			// 이 경우 추가 검증 로직 또는 관리자 승인 필요 여부 등을 결정
			// 현재는 단순히 경고 로그만 남기지만, 필요에 따라 예외를 던지거나 승인 프로세스를 시작할 수 있음
		}
	}

	/**
	 * 계좌번호 검증
	 * @param userId 사용자 ID
	 * @param accountNumber 계좌번호
	 */
	public void validateAccountNumber(Long userId, String accountNumber, String currencyCode) {
		// 계좌번호 소유주인지 검증
		if(currencyCode.equals(CurrencyCode.KRW.getCode())) {
			// 원화 계좌인 경우
			if (!krwAccountService.isAccountOwner(userId, accountNumber)) {
				log.warn("계좌번호 소유주 검증 실패: userId={}, accountNumber={}", userId, accountNumber);
				throw new AccountOwnershipMismatchException();
			}
		} else {
			// 외화 계좌인 경우
			if (!fcyAccountService.isAccountOwner(userId, accountNumber)) {
				log.warn("계좌번호 소유주 검증 실패: userId={}, accountNumber={}", userId, accountNumber);
				throw new AccountOwnershipMismatchException();
			}
		}

		log.debug("계좌번호 소유주 검증 통과: userId={}, accountNumber={}", userId, accountNumber);
	}
}
