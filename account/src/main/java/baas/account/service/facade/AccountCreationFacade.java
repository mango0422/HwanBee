package baas.account.service.facade;

import static baas.accountdomain.entity.common.CurrencyCode.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import baas.account.dto.request.AccountCreationReqDto;
import baas.account.dto.response.AccountCreationResDto;
import baas.account.service.account.AccountRestrictionService;
import baas.account.service.account.AccountService;
import baas.account.service.account.AccountValidationService;
import baas.account.service.account.FcyAccountService;
import baas.account.service.account.KrwAccountService;
import baas.account.service.account.UserTermAgreementService;
import baas.account.service.product.ProductService;
import baas.accountdomain.entity.common.CurrencyCode;
import baas.accountdomain.entity.fcy.FcyAccount;
import baas.accountdomain.entity.krw.KrwAccount;
import baas.accountdomain.entity.product.Product;
import baas.accountdomain.global.exception.currency.CurrencyNotSupportedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountCreationFacade {
	private final AccountValidationService validationService;
	private final FcyAccountService fcyAccountService;
	private final KrwAccountService krwAccountService;
	private final UserTermAgreementService termAgreementService;
	private final AccountRestrictionService restrictionService;
	private final ProductService productService;

	/**
	 * 계좌 생성 프로세스
	 * @param request 계좌 생성 요청 DTO
	 * @return 계좌 생성 응답 DTO
	 */
	// 트랜잭션 없이 처리하거나 각 서비스에서 개별 트랜잭션 관리
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public AccountCreationResDto createAccount(Long userId, AccountCreationReqDto request) {

		// 1. 상품 코드에 해당하는 상품 정보 조회
		Product product = productService.getProductByCode(request.productCode());

		// 2. 계좌 개설 유효성 검증 (중복 개설 제한, 상품 조건 확인 등)
		validationService.validateAccountCreation(userId, request, product);

		// 3. 통화 코드에 따라 계좌 생성 분기 처리
		switch (fromCode(request.currencyCode())) {
			case KRW -> {
				// 3-1. 국내 통화(KRW) 계좌 생성
				KrwAccount account = krwAccountService.createAccount(userId, request, product);

				// 4. 사용자 약관 동의 여부 저장
				termAgreementService.checkTermAgreements(userId, product.getProductId(), request.agreedTermIds());

				// 5. 계좌 개설 제한(예: 일정 기간 내 중복 개설 금지) 정보 업데이트
				restrictionService.updateRestriction(userId, account.getOpenDate());

				// 6. 응답 DTO 생성 및 반환
				return AccountCreationResDto.of(account, product.getProductType());
			}
			case USD, EUR, JPY, CNY, VND, INR -> {
				// 3-2. 외화(FCY) 계좌 생성
				FcyAccount account = fcyAccountService.createAccount(userId, request, product);

				// 4. 사용자 약관 동의 여부 저장
				termAgreementService.checkTermAgreements(userId, product.getProductId(), request.agreedTermIds());

				// 5. 계좌 개설 제한 정보 업데이트
				restrictionService.updateRestriction(userId, account.getOpenDate());

				// 6. 응답 DTO 생성 및 반환
				return AccountCreationResDto.of(account, product.getProductType());
			}
			default -> throw new CurrencyNotSupportedException();
		}
	}


}
