package baas.account.service.product;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import baas.accountdomain.entity.product.Product;
import baas.accountdomain.repository.common.ProductRepository;
import baas.accountdomain.global.config.ProductConfig;
import baas.accountdomain.global.exception.product.ProductNotActiveException;
import baas.accountdomain.global.exception.product.ProductNotFoundException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 상품 서비스
 * 상품 관련 비즈니스 로직 처리
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

	private final ProductRepository productRepository;

	private final ProductConfig productConfig;

	/**
	 * 상품 유효성 검증
	 * 계좌 생성에 사용될 상품의 유효성을 검사
	 * 상품이 비활성화 상태인지, 이율이 유효한 범위 내인지, 기간 제한 및 잔액 제한이 적절한지 확인
	 * @param product 상품 정보
	 */
	@Transactional(readOnly = true, transactionManager = "krwTransactionManager")
	public void validateProduct(Product product) {
		log.debug("상품 유효성 검증 시작: productCode={}", product.getProductCode());

		// 상품 활성 상태 확인
		if (!product.isActive()) {
			log.warn("비활성화된 상품: productId={}", product.getProductCode());
			throw new ProductNotActiveException();
		}

		// 3. 기본 이율 확인
		validateInterestRate(product);

		// 4. 기간 제한 상품 확인
		validateTermLimits(product);

		// 5. 잔액 제한 확인
		validateBalanceLimits(product);

		log.debug("상품 유효성 검증 완료: productCode={}, productName={}",
			product.getProductCode(), product.getName());
	}

	/**
	 * 이율 유효성 검증
	 */
	private void validateInterestRate(Product product) {
		// 이율이 유효한 범위 내인지 확인
		BigDecimal maxAllowedRate = productConfig.getMaxAllowedRate();

		if (product.getBaseInterestRate().compareTo(BigDecimal.ZERO) < 0) {
			log.warn("음수 이율: productId={}, rate={}",
				product.getProductId(), product.getBaseInterestRate());
			//throw new AccountCreationException("이율은 0 이상이어야 합니다.");
		}

		if (product.getBaseInterestRate().compareTo(maxAllowedRate) > 0) {
			log.warn("최대 허용 이율 초과: productId={}, rate={}, maxRate={}",
				product.getProductId(), product.getBaseInterestRate(), maxAllowedRate);
			//throw new AccountCreationException("이율이 최대 허용 범위를 초과합니다.");
		}
	}

	/**
	 * 기간 제한 유효성 검증
	 */
	private void validateTermLimits(Product product) {
		// 기간 제한 상품인 경우 추가 검증
		if (product.isTermLimited()) {
			// 최소/최대 가능 기간 확인
			if (product.getTermMonths() < 1) {
				log.warn("유효하지 않은 계약 기간: productId={}, termMonths={}",
					product.getProductId(), product.getTermMonths());
				//throw new AccountCreationException("계약 기간은 최소 1개월 이상이어야 합니다.");
			}

			int maxAllowedTerm = 60; // 예: 최대 60개월(5년)
			if (product.getTermMonths() > maxAllowedTerm) {
				log.warn("최대 허용 계약 기간 초과: productId={}, termMonths={}, maxTerm={}",
					product.getProductId(), product.getTermMonths(), maxAllowedTerm);
				//throw new AccountCreationException("계약 기간이 최대 허용 범위를 초과합니다.");
			}

		}
	}

	/**
	 * 잔액 제한 유효성 검증
	 */
	private void validateBalanceLimits(Product product) {
		// 최소 잔액 요구사항이 있는 경우
		if (product.hasMinBalanceRequirement()) {
			// 최소 잔액이 음수인 경우
			if (product.getMinBalance().compareTo(BigDecimal.ZERO) < 0) {
				log.warn("음수 최소 잔액: productId={}, minBalance={}",
					product.getProductId(), product.getMinBalance());
				//throw new AccountCreationException("최소 잔액은 0 이상이어야 합니다.");
			}
		}

		// 최대 잔액 한도가 있는 경우
		if (product.hasMaxBalanceLimit()) {
			// 최대 잔액이 최소 잔액보다 작은 경우
			if (product.getMinBalance() != null &&
				product.getMaxBalance().compareTo(product.getMinBalance()) < 0) {
				log.warn("최대 잔액이 최소 잔액보다 작음: productId={}, minBalance={}, maxBalance={}",
					product.getProductId(), product.getMinBalance(), product.getMaxBalance());
				//throw new AccountCreationException("최대 잔액은 최소 잔액 이상이어야 합니다.");
			}

			// 최대 잔액 한도가 음수인 경우
			if (product.getMaxBalance().compareTo(BigDecimal.ZERO) < 0) {
				log.warn("음수 최대 잔액: productId={}, maxBalance={}",
					product.getProductId(), product.getMaxBalance());
				//throw new AccountCreationException("최대 잔액은 0 이상이어야 합니다.");
			}

			// 최대 허용 잔액 확인 (예: 10억원)
			BigDecimal maxAllowedBalance = new BigDecimal("1000000000");
			if (product.getMaxBalance().compareTo(maxAllowedBalance) > 0) {
				log.warn("최대 허용 잔액 초과: productId={}, maxBalance={}, maxAllowed={}",
					product.getProductId(), product.getMaxBalance(), maxAllowedBalance);
				//throw new AccountCreationException("최대 잔액이 허용 범위를 초과합니다.");
			}
		}
	}


	/**
	 * 상품의 최대 잔액 한도 조회
	 * 상품에 최대 잔액이 설정되지 않은 경우 설정 파일의 기본값 사용
	 */
	@Transactional(readOnly = true, transactionManager = "krwTransactionManager")
	public BigDecimal getMaxBalance(String productCode) {
		return productRepository.findByProductCode(productCode)
			.map(product -> product.getMaxBalance() != null ?
				product.getMaxBalance() :
				productConfig.getDefaultMaxBalance()) // 설정에서 로드한 기본값 사용
			.orElseThrow(() -> {
				log.warn("존재하지 않는 상품 Code로 최대 잔액 조회 시도: {}", productCode);
				return new ProductNotFoundException();
			});
	}

	/**
	 * 상품의 기준 이율 조회
	 * 상품에 기준 이율이 설정되지 않은 경우 설정 파일의 기본값 사용
	 */
	@Transactional(readOnly = true, transactionManager = "krwTransactionManager")
	public BigDecimal getBaseInterestRate(String productCode) {
		return productRepository.findByProductCode(productCode)
			.map(product -> product.getBaseInterestRate() != null ?
				product.getBaseInterestRate() :
				productConfig.getDefaultInterestRate())
			.orElseThrow(() -> {
				log.warn("존재하지 않는 상품 Code로 기준 이율 조회 시도: {}", productCode);
				return new ProductNotFoundException();
			});
	}

	/**
	 * 상품 코드로 상품 조회
	 */
	@Transactional(readOnly = true, transactionManager = "krwTransactionManager")
	public Product getProductByCode(String productCode) {
		return productRepository.findByProductCode(productCode)
			.orElseThrow(() -> {
				log.warn("존재하지 않는 상품 Code로 상품 조회 시도: {}", productCode);
				return new ProductNotFoundException();
			});
	}
}
