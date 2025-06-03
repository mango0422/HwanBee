package baas.account.service.account;



import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import baas.account.dto.request.AccountCreationReqDto;

import baas.account.service.product.ProductService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccountService {

	private final ProductService productService;


	/**
	 * 계좌 생성 시 기본 한도 계산
	 * @param request 계좌 생성 요청 DTO
	 * @return 계산된 기본 한도 금액
	 */
	BigDecimal determineBalanceLimit(AccountCreationReqDto request) {
		if (request.productCode() != null) {
			return productService.getMaxBalance(request.productCode());
		}
		return BigDecimal.ZERO;
	}

	/**
	 * 계좌 생성 시 기본 한도 계산
	 * @param request 계좌 생성 요청 DTO
	 * @return 계산된 기본 한도 금액
	 */
	BigDecimal determineInterestRate(AccountCreationReqDto request) {
		if (request.productCode() != null) {
			return productService.getBaseInterestRate(request.productCode());
		}
		return BigDecimal.ZERO;
	}

}
