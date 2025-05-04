package baas.account.service.facade;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import baas.account.dto.request.AccountCreationReqDto;
import baas.account.dto.response.AccountCreationResDto;
import baas.account.entity.account.Account;
import baas.account.entity.product.Product;
import baas.account.service.account.AccountRestrictionService;
import baas.account.service.account.AccountService;
import baas.account.service.account.AccountValidationService;
import baas.account.service.account.UserTermAgreementService;
import baas.account.service.product.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountCreationFacade {
	private final AccountValidationService validationService;
	private final AccountService accountService;
	private final UserTermAgreementService termAgreementService;
	private final AccountRestrictionService restrictionService;
	private final ProductService productService;

	/**
	 * 계좌 생성 프로세스
	 * @param request 계좌 생성 요청 DTO
	 * @return 계좌 생성 응답 DTO
	 */

	@Transactional
	public AccountCreationResDto createAccount(Long userId, AccountCreationReqDto request) {

		// 1. 요청 데이터 검증
		Product product = productService.getProductByCode(request.productCode());

		// 2. 유효성 검증 (재개설 제한, 상품 유효성 등)
		validationService.validateAccountCreation(userId, request, product);

		// 3. 계좌 생성
		Account account = accountService.createAccount(userId, request, product);

		// 4. 약관 동의 정보 저장
		termAgreementService.checkTermAgreements(
			userId,
			product.getProductId(),
			request.agreedTermIds()
		);

		// 5. 계좌 개설 제한 정보 업데이트
		restrictionService.updateRestriction(userId, account.getOpenDate());

		// 6. 응답 생성
		return AccountCreationResDto.from(account);
	}

}
