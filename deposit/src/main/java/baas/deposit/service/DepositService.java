package baas.deposit.service;


import static baas.deposit.entity.CurrencyCode.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import baas.deposit.entity.CurrencyCode;
import baas.deposit.entity.Deposit;

import baas.deposit.entity.DepositStatus;
import baas.deposit.repository.DepositRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class DepositService {

	private final DepositRepository depositRepository;



	/**
	 * 입금 처리를 수행합니다.
	 */
	@Transactional
	public Deposit processDeposit(
		String depositId,
		String accountNumber,
		Long amount,
		String currency,
		String requestDateTime,
		String purpose,
		String requesterSystem) {

		LocalDateTime requestTime = parseDateTime(requestDateTime);

		Deposit deposit = Deposit.builder()
			.depositId(depositId)
			.accountNumber(accountNumber)
			.amount(BigDecimal.valueOf(amount))
			.currencyCode(fromCode(currency))
			.status(DepositStatus.PENDING)
			.requestDatetime(requestTime)
			.purpose(purpose)
			.requesterSystem(requesterSystem)
			.build();

		depositRepository.save(deposit);

		try {
			/* 3. 계좌 존재 여부 확인
			if (!accountService.accountExists(accountNumber)) {
				deposit.setStatus(DepositEntity.DepositStatus.FAILED);
				deposit.setSuccess(false);
				deposit.setResultMessage("계좌가 존재하지 않습니다.");
				deposit.setProcessedAt(LocalDateTime.now());
				return depositRepository.save(deposit);
			}

			// 4. 코어 뱅킹 시스템(CBS)에 입금 요청
			AccountUpdateResult result = accountService.depositToAccount(
				accountNumber, amount, currency, transactionId, purpose);

			// 5. 결과 업데이트
			deposit.setSuccess(result.isSuccess());
			deposit.setProcessedAt(LocalDateTime.now());

			if (result.isSuccess()) {
				deposit.setStatus(DepositEntity.DepositStatus.COMPLETED);
				deposit.setResultMessage("입금 처리가 완료되었습니다.");
			} else {
				deposit.setStatus(DepositEntity.DepositStatus.FAILED);
				deposit.setResultMessage(result.getMessage());
			}

			 */

			return depositRepository.save(deposit);

		} catch (Exception e) {
			/* 6. 예외 발생 시 처리
			deposit.setStatus(DepositEntity.DepositStatus.FAILED);
			deposit.setSuccess(false);
			deposit.setResultMessage("처리 중 오류가 발생했습니다: " + e.getMessage());
			deposit.setProcessedAt(LocalDateTime.now());
			return depositRepository.save(deposit);
			 */
			return depositRepository.save(deposit);
		}
	}

	/**
	 * 날짜 문자열을 LocalDateTime으로 변환합니다.
	 * ISO 8601 형식 또는 epoch millis 형식을 지원합니다.
	 */
	private LocalDateTime parseDateTime(String dateTimeStr) {
		try {
			// epoch millis로 가정
			if (dateTimeStr.matches("\\d+")) {
				long epochMillis = Long.parseLong(dateTimeStr);
				return LocalDateTime.ofEpochSecond(epochMillis / 1000,
					(int)((epochMillis % 1000) * 1000000),
					java.time.ZoneOffset.UTC);
			}

			// ISO 8601 형식으로 가정
			return LocalDateTime.parse(dateTimeStr, DateTimeFormatter.ISO_DATE_TIME);
		} catch (Exception e) {
			// 파싱 실패 시 현재 시간 사용
			return LocalDateTime.now();
		}
	}

	/**
	 * 트랜잭션 ID로 입금 내역을 조회합니다.
	 */
	public Optional<Deposit> getDepositByDepositId(String depositId) {
		return depositRepository.findByDepositId(depositId);
	}


	// 상위 트랜잭션 ID로 입금 조회
	public List<Deposit> findByParentTransactionId(String parentTransactionId) {
		return depositRepository.findByParentTransactionId(parentTransactionId);
	}


}

