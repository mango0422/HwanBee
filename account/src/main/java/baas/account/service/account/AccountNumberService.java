package baas.account.service.account;

import org.springframework.stereotype.Service;

import baas.accountdomain.entity.product.ProductType;
import baas.accountdomain.global.constants.AccountConstants;
import baas.accountdomain.global.exception.account.AccountTypeNotFoundException;
import baas.accountdomain.repository.fcy.FcyAccountRepository;
import baas.accountdomain.repository.krw.KrwAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountNumberService {

	private final FcyAccountRepository fcyAccountRepository;
	private final KrwAccountRepository krwAccountRepository;

	/**
	 * 계좌 유형에 따라 고유한 계좌번호 생성
	 * @param productType 계좌 유형
	 * @return 생성된 고유 계좌번호
	 */
	public String generateUniqueAccountNumber(ProductType productType) {
		switch (productType) {
			case KRW_SAVINGS:
				return generateAccountNumber(
					AccountConstants.KRW_SAVINGS_TYPE_CODE,
					getSubjectCodeByProductType(productType),
					productType
				);
			case MULTI_CURRENCY_SAVINGS:
				return generateAccountNumber(
					AccountConstants.MULTI_CURRENCY_SAVINGS_TYPE_CODE,
					getSubjectCodeByProductType(productType),
					productType
				);
			default:
				throw new AccountTypeNotFoundException();
		}
	}

	/**
	 * 계좌번호 생성 (15YYY-CZZ-ZZZZZZ 형식)
	 */
	private String generateAccountNumber(String typeCode, String subjectCode, ProductType productType) {
		java.util.Random random = new java.util.Random();
		String accountNumber;
		int attempts = 0;

		do {
			StringBuilder sb = new StringBuilder();
			sb.append(typeCode);
			sb.append(subjectCode);
			sb.append("-");

			int checkDigit = random.nextInt(10);
			sb.append(checkDigit);

			sb.append(String.format("%02d", random.nextInt(100))).append("-");
			sb.append(String.format("%06d", random.nextInt(1000000)));

			accountNumber = sb.toString();
			attempts++;

			if (attempts > 10) {
				log.warn("계좌번호 생성 10회 시도 후에도 고유한 번호를 찾지 못했습니다.");
				long timestamp = System.currentTimeMillis() % 1000000;
				accountNumber = String.format("%s%s-%d%02d-%06d",
					typeCode,
					subjectCode,
					checkDigit,
					random.nextInt(100),
					timestamp);
				break;
			}
		} while (accountNumberExists(accountNumber, productType));

		log.debug("고유한 계좌번호 생성 완료: {}, 시도횟수: {}", accountNumber, attempts);
		return accountNumber;
	}

	/**
	 * 상품 유형에 따른 계좌번호 중복 확인
	 */
	private boolean accountNumberExists(String accountNumber, ProductType productType) {
		switch (productType) {
			case KRW_SAVINGS:
				return krwAccountRepository.existsByAccountNumber(accountNumber);
			case MULTI_CURRENCY_SAVINGS:
				return fcyAccountRepository.existsByAccountNumber(accountNumber);
			default:
				throw new AccountTypeNotFoundException();
		}
	}

	/**
	 * 과목코드 맵핑
	 */
	private String getSubjectCodeByProductType(ProductType productType) {
		switch (productType) {
			case KRW_SAVINGS:
			case MULTI_CURRENCY_SAVINGS:
				return "002";
			default:
				return "006";
		}
	}
}
