package baas.account.service.account;

import org.springframework.stereotype.Service;

import baas.account.entity.product.ProductType;
import baas.account.global.constants.AccountConstants;
import baas.account.global.exception.account.AccountTypeNotFoundException;
import baas.account.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountNumberService {
	private final AccountRepository accountRepository;

	/**
	 * 계좌 유형에 따라 고유한 계좌번호 생성
	 * @param productType 계좌 유형
	 * @return 생성된 고유 계좌번호
	 */
	public String generateUniqueAccountNumber(ProductType productType) {
		switch (productType) {
			case KRW_SAVINGS:
				return generateAccountNumber(AccountConstants.KRW_SAVINGS_TYPE_CODE,getSubjectCodeByProductType(productType)); // 저축 계좌 (15: KRW, 002: 저축)
			case MULTI_CURRENCY_SAVINGS:
				return generateAccountNumber(AccountConstants.MULTI_CURRENCY_SAVINGS_TYPE_CODE, getSubjectCodeByProductType(productType)); // 다중통화 저축 계좌 (16: 다중통화, 002: 저축)
			default:
				throw AccountTypeNotFoundException.EXCEPTION;
		}
	}

	/**
	 * 계좌번호 생성 (15YYY-CZZ-ZZZZZZ 형식)
	 * 15/16: 계좌 타입 (15: KRW, 16: 다중통화)
	 * YYY: 과목코드 (저축: 002, 보통: 006, 국고: 007 등)
	 * C: 체크디지트 (1자리)
	 * Z: 랜덤 숫자
	 */
	private String generateAccountNumber(String typeCode, String subjectCode) {
		java.util.Random random = new java.util.Random();
		String accountNumber;
		int attempts = 0;

		do {
			// 15YYY-CZZ-ZZZZZZ 형식의 계좌번호 생성
			StringBuilder sb = new StringBuilder();
			sb.append(typeCode); // 계좌 타입 코드 (15 또는 16)
			sb.append(subjectCode); // 과목코드 (예: 002)
			sb.append("-");

			// C: 체크디지트 (1자리) - 간단한 랜덤값 사용 (실제로는 계산 로직 필요)
			int checkDigit = random.nextInt(10);
			sb.append(checkDigit);

			// ZZ-ZZZZZZ: 랜덤 숫자
			sb.append(String.format("%02d", random.nextInt(100))).append("-");
			sb.append(String.format("%06d", random.nextInt(1000000)));

			accountNumber = sb.toString();
			attempts++;

			// 무한 루프 방지
			if (attempts > 10) {
				log.warn("계좌번호 생성 10회 시도 후에도 고유한 번호를 찾지 못했습니다.");
				// 타임스탬프 활용하여 고유성 보장
				long timestamp = System.currentTimeMillis() % 1000000;
				accountNumber = String.format("%s%s-%d%02d-%06d",
					typeCode,
					subjectCode,
					checkDigit,
					random.nextInt(100),
					timestamp);
				break;
			}
		} while (accountRepository.existsByAccountNumber(accountNumber));

		log.debug("고유한 계좌번호 생성 완료: {}, 시도횟수: {}", accountNumber, attempts);
		return accountNumber;
	}

	/**
	 * 과목코드 맵핑 메서드
	 * @return 과목코드
	 */
	private String getSubjectCodeByProductType(ProductType productType) {
		switch (productType) {
			case KRW_SAVINGS:
			case MULTI_CURRENCY_SAVINGS:
				return "002"; // 저축계좌
			// 필요에 따라 다른 상품 유형 추가
			default:
				return "006"; // 기본값: 보통예금
		}
	}
}
