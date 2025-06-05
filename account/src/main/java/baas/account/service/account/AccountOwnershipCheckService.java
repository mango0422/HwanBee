package baas.account.service.account;

import java.util.List;

import org.springframework.stereotype.Service;

import baas.account.grpc.server.exception.ErrorMessages;
import baas.accountdomain.entity.common.CurrencyCode;
import baas.accountdomain.global.exception.account.AccountOwnershipMismatchException;
import baas.accountdomain.global.exception.currency.CurrencyNotSupportedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccountOwnershipCheckService {

	private final List<AccountOwnershipService> ownershipServices;

	/**
	 * 사용자의 계좌 소유권 확인
	 */
	public boolean validateUserAccountOwnership(Long userId, String accountNumber, String currencyCode) {

		log.info("계좌 소유권 확인 시작: userId={}, accountNumber={}, currencyCode={}",
			userId, accountNumber, currencyCode);

		AccountOwnershipService service = findOwnershipServiceByCurrency(currencyCode);
		return service.validateAccountOwnership(userId, accountNumber, currencyCode);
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
			.orElseThrow(() -> new IllegalArgumentException(ErrorMessages.CURRENCY_NOT_SUPPORTED));
	}

}
