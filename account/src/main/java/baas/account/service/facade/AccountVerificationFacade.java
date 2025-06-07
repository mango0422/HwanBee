package baas.account.service.facade;

import java.util.List;

import org.springframework.stereotype.Service;

import baas.account.dto.request.VerificationConfirmReqDto;
import baas.account.dto.request.VerificationReqDto;
import baas.account.dto.response.VerificationConfirmResDto;
import baas.account.dto.response.VerificationResDto;
import baas.account.service.verification.AccountConfirmVerificationService;
import baas.account.service.verification.AccountVerificationService;
import baas.accountdomain.entity.common.CurrencyCode;
import baas.accountdomain.entity.product.ProductType;
import baas.accountdomain.global.exception.currency.CurrencyNotSupportedException;
import baas.accountdomain.global.exception.verification.VerificationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountVerificationFacade {

	private final List<AccountVerificationService> verificationServices;
	private final AccountOwnershipFacade ownershipFacade;
	private final AccountConfirmVerificationService confirmVerificationService;

	public VerificationResDto requestVerification(Long userId, VerificationReqDto dto) {
		try {
			AccountVerificationService service = findServiceByCurrency(dto.currencyCode());

			// 1. 계좌 소유권 확인
			ownershipFacade.validateUserAccountOwnership(userId, dto.accountNumber(), dto.currencyCode());

			// 2. 인증코드 생성
			String verificationCode = generateCode();
			log.info("인증코드 생성 완료: accountNumber={}, code={}", dto.accountNumber(), verificationCode);

			// 3. 0원 송금 실행
			String transactionId = service.sendVerificationAmount(
				dto.accountNumber(),
				dto.currencyCode(),
				verificationCode
			);

			log.info("0원 송금 요청 성공: transactionId={}, accountNumber={}",
				transactionId, dto.accountNumber());

			// 4. 성공 응답 반환
			return VerificationResDto.success(transactionId);

		} catch (VerificationException e) {
			log.error("인증 요청 실패: {}", e.getMessage());
			return VerificationResDto.failure(e.getMessage());
		} catch (Exception e) {
			log.error("인증 요청 중 예상치 못한 오류 발생", e);
			return VerificationResDto.failure("인증 요청 중 오류가 발생했습니다.");
		}
	}

	public VerificationConfirmResDto confirmVerification(Long userId, VerificationConfirmReqDto dto) {
		// 1. 인증 확인 서비스 호출
		return confirmVerificationService.confirmVerification(userId, dto);
	}

	private AccountVerificationService findServiceByCurrency(String currencyCode) {
		if (currencyCode == null) {
			throw new IllegalArgumentException("통화 코드가 누락되었습니다");
		}

		return verificationServices.stream()
			.filter(service -> {
				ProductType supportedType = service.getSupportedAccountType();
				if (CurrencyCode.KRW.getCode().equals(currencyCode)) {
					return supportedType == ProductType.KRW_SAVINGS;
				} else {
					return supportedType != ProductType.KRW_SAVINGS;
				}
			})
			.findFirst()
			.orElseThrow(() -> new CurrencyNotSupportedException());
	}

	// 3자리 숫자 코드 (000 ~ 999)
	private String generateCode() {
		int code = (int)(Math.random() * 1000); // 0 ~ 999
		return String.format("%03d", code); // 001 ~ 999
	}

}
