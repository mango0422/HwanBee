package baas.account.service.account;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import baas.accountdomain.entity.common.CurrencyCode;
import baas.accountdomain.repository.fcy.FcyAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class FcyAccountOwnershipServiceImpl implements AccountOwnershipService {

	private final FcyAccountRepository fcyAccountRepository;

	@Override
	@Transactional(transactionManager = "fcyTransactionManager", readOnly = true)
	public boolean validateAccountOwnership(Long userId, String accountNumber, String currencyCode) {
		if (CurrencyCode.KRW.getCode().equals(currencyCode)) {
			return false;
		}

		log.info("FCY 계좌 소유권 확인: userId={}, accountNumber={}, currencyCode={}",
			userId, accountNumber, currencyCode);

		return fcyAccountRepository.existsByUserIdAndAccountNumberAndCurrencyCode(
			userId, accountNumber, currencyCode);
	}

	@Override
	@Transactional(transactionManager = "fcyTransactionManager", readOnly = true)
	public List<String> getUserAccountNumbers(Long userId, String currencyCode) {
		if (CurrencyCode.KRW.getCode().equals(currencyCode)) {
			return List.of();
		}

		log.info("사용자 FCY 계좌 목록 조회: userId={}, currencyCode={}", userId, currencyCode);

		return fcyAccountRepository.findAccountNumbersByUserIdAndCurrencyCode(userId, currencyCode);
	}
}
