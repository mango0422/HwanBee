package baas.account.service.account;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import baas.accountdomain.entity.common.CurrencyCode;
import baas.accountdomain.repository.krw.KrwAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class KrwAccountOwnershipServiceImpl implements AccountOwnershipService {

	private final KrwAccountRepository krwAccountRepository;

	@Override
	@Transactional(transactionManager = "krwTransactionManager", readOnly = true)
	public boolean validateAccountOwnership(Long userId, String accountNumber, String currencyCode) {
		if (!CurrencyCode.KRW.getCode().equals(currencyCode)) {
			return false;
		}

		log.info("KRW 계좌 소유권 확인: userId={}, accountNumber={}", userId, accountNumber);

		return krwAccountRepository.existsByUserIdAndAccountNumber(userId, accountNumber);
	}

	@Override
	@Transactional(transactionManager = "krwTransactionManager", readOnly = true)
	public List<String> getUserAccountNumbers(Long userId, String currencyCode) {
		if (!CurrencyCode.KRW.getCode().equals(currencyCode)) {
			return List.of();
		}

		log.info("사용자 KRW 계좌 목록 조회: userId={}", userId);

		return krwAccountRepository.findAccountNumbersByUserId(userId);
	}
}
