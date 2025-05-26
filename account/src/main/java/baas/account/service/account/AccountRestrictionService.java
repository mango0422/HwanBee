package baas.account.service.account;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import baas.accountdomain.entity.common.AccountCreationRestriction;
import baas.accountdomain.global.exception.account.AccountCreationRestrictionException;

import baas.accountdomain.repository.common.AccountCreationRestrictionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 계좌 생성 제한 관리 서비스
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(transactionManager = "krwTransactionManager")
public class AccountRestrictionService {

	@Value("${baas.account.limit.max-accounts-per-user}")
	private int maxAccountsPerUser;
	private final AccountCreationRestrictionRepository restrictionRepository;

	/**
	 * 계좌 생성 제한 확인
	 */
	public void checkRestriction(Long userId, LocalDate accountOpenDate) {
		Optional<AccountCreationRestriction> restrictionOpt = restrictionRepository.findByUserId(userId);

		if (restrictionOpt.isPresent()) {
			AccountCreationRestriction restriction = restrictionOpt.get();

			if (accountOpenDate.isBefore(restriction.getRestrictionEndDate())) {
				log.warn("계좌 개설 제한 감지: userId={}, 제한종료시각={}",
					userId, restriction.getRestrictionEndDate());

				throw new AccountCreationRestrictionException();
			}
		}
	}

	/**
	 * 계좌 생성 후 제한 정보 업데이트
	 */
	public void updateRestriction(Long userId, LocalDate accountOpenDate) {
		LocalDate restrictionEnd = accountOpenDate.plusDays(maxAccountsPerUser);

		AccountCreationRestriction restriction = restrictionRepository.findByUserId(userId)
			.orElse(AccountCreationRestriction.builder()
				.userId(userId)
				.build());

		restriction.setLastAccountCreatedDate(accountOpenDate);
		restriction.setRestrictionEndAt(restrictionEnd);

		restrictionRepository.save(restriction);
		log.debug("계좌 생성 제한 정보 업데이트: userId={}, 제한종료시각={}", userId, restrictionEnd);
	}

}
