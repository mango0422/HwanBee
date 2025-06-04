package baas.account.service.facade;

import java.util.List;

import org.springframework.stereotype.Service;

import baas.account.service.account.AccountOwnershipService;
import baas.account.service.account.FcyAccountOwnershipServiceImpl;
import baas.account.service.account.KrwAccountOwnershipServiceImpl;
import baas.accountdomain.entity.common.CurrencyCode;
import baas.accountdomain.global.exception.account.AccountOwnershipMismatchException;
import baas.accountdomain.global.exception.currency.CurrencyNotSupportedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountOwnershipFacade {

	private final List<AccountOwnershipService> ownershipServices;

	/**
	 * 사용자의 계좌 소유권 확인
	 */
	public boolean validateUserAccountOwnership(Long userId, String accountNumber, String currencyCode) {
		if (userId == null || accountNumber == null || currencyCode == null) {
			throw new IllegalArgumentException("필수 파라미터가 누락되었습니다");
		}

		log.info("계좌 소유권 확인 시작: userId={}, accountNumber={}, currencyCode={}",
			userId, accountNumber, currencyCode);

		AccountOwnershipService service = findOwnershipServiceByCurrency(currencyCode);
		boolean isOwner = service.validateAccountOwnership(userId, accountNumber, currencyCode);

		if (!isOwner) {
			log.warn("계좌 소유권 확인 실패: userId={}, accountNumber={}", userId, accountNumber);
			throw new AccountOwnershipMismatchException();
		}

		log.info("계좌 소유권 확인 성공: userId={}, accountNumber={}", userId, accountNumber);
		return true;
	}

	/**
	 * 사용자의 계좌 목록 조회
	 */
	public List<String> getUserAccountNumbers(Long userId, String currencyCode) {
		if (userId == null || currencyCode == null) {
			throw new IllegalArgumentException("필수 파라미터가 누락되었습니다");
		}

		AccountOwnershipService service = findOwnershipServiceByCurrency(currencyCode);
		return service.getUserAccountNumbers(userId, currencyCode);
	}

	private AccountOwnershipService findOwnershipServiceByCurrency(String currencyCode) {
		return ownershipServices.stream()
			.filter(service -> {
				if (CurrencyCode.KRW.getCode().equals(currencyCode)) {
					return service instanceof KrwAccountOwnershipServiceImpl;
				} else {
					return service instanceof FcyAccountOwnershipServiceImpl;
				}
			})
			.findFirst()
			.orElseThrow(() -> new CurrencyNotSupportedException());
	}
}
