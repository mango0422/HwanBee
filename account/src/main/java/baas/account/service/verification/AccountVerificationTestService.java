package baas.account.service.verification;

import static baas.accountdomain.entity.product.ProductType.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import baas.account.dto.request.VerificationConfirmReqDto;
import baas.account.dto.request.VerificationReqDto;
import baas.account.dto.response.VerificationConfirmResDto;
import baas.account.dto.response.VerificationResDto;
import baas.account.entity.VerificationStatus;
import baas.accountdomain.entity.product.Product;
import baas.accountdomain.entity.product.ProductType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccountVerificationTestService {


	// 테스트용 하드코딩 값들
	private static final String TEST_TRANSACTION_ID = "veri202405210001";
	private static final String TEST_VERIFICATION_CODE = "111";
	private static final String TEST_ACCOUNT_NUMBER = "110123456789";
	private static final String TEST_CURRENCY_CODE = "KRW";
	private static final int MAX_ATTEMPTS = 3; // 최대 시도 횟수

	// 인메모리 저장소 (테스트용)
	private final Map<String, VerificationSession> verificationSessions = new ConcurrentHashMap<>();

	/**
	 * 1원 송금 요청 (테스트용 - 하드코딩)
	 */
	public VerificationResDto requestVerification(VerificationReqDto request) {
		log.info("테스트 1원 인증 요청: accountNumber={}, currencyCode={}",
			request.accountNumber(), request.currencyCode());
		// 계좌 유효한지 확인
		if (!TEST_ACCOUNT_NUMBER.equals(request.accountNumber()) ||
			!TEST_CURRENCY_CODE.equals(request.currencyCode())) {
			log.warn("유효하지 않은 계좌 정보: accountNumber={}, currencyCode={}",
				request.accountNumber(), request.currencyCode());
			return VerificationResDto.failure("유효하지 않은 계좌 정보입니다.");
		}

		// 테스트용 검증 세션 생성
		VerificationSession session = VerificationSession.builder()
			.transactionId(TEST_TRANSACTION_ID)
			.accountNumber(request.accountNumber())
			.currencyCode(request.currencyCode())
			.verificationCode(TEST_VERIFICATION_CODE)
			.expirationTime(LocalDateTime.now().plusMinutes(10))
			.build();

		// 인메모리 저장
		verificationSessions.put(TEST_TRANSACTION_ID, session);

		log.info("테스트 1원 송금 완료: transactionId={}, 인증번호={}",
			TEST_TRANSACTION_ID, TEST_VERIFICATION_CODE);


		return VerificationResDto.success(TEST_TRANSACTION_ID);
	}

	/**
	 * 인증코드 확인 (테스트용 - 111만 성공)
	 */
	public VerificationConfirmResDto confirmVerification(VerificationConfirmReqDto request) {
		log.info("테스트 인증코드 확인 요청: transactionId={}, inputCode={}",
			request.transactionId(), request.inputCode());

		// 1. 세션 조회
		VerificationSession session = verificationSessions.get(request.transactionId());
		if (session == null) {
			log.warn("존재하지 않는 거래ID: {}", request.transactionId());
			return createFailureResponse("존재하지 않는 거래ID입니다.");
		}

		// 2. 세션 상태 검증
		if (!VerificationStatus.PENDING.equals(session.getStatus())) {
			log.warn("이미 처리된 인증 요청: transactionId={}, status={}",
				request.transactionId(), session.getStatus());
			return createFailureResponse("이미 처리된 인증 요청입니다.");
		}

		// 3. 만료 시간 확인
		if (LocalDateTime.now().isAfter(session.getExpirationTime())) {
			session.setStatus(VerificationStatus.EXPIRED);
			verificationSessions.put(request.transactionId(), session);
			log.warn("인증 시간 만료: transactionId={}", request.transactionId());
			return createFailureResponse("인증 시간이 만료되었습니다.");
		}

		// 4. 최대 시도 횟수 확인
		if (session.getAttemptCount() >= MAX_ATTEMPTS) {
			session.setStatus(VerificationStatus.FAILED);
			verificationSessions.put(request.transactionId(), session);
			log.warn("최대 시도 횟수 초과: transactionId={}", request.transactionId());
			return createFailureResponse("최대 시도 횟수를 초과했습니다.");
		}

		// 5. 시도 횟수 증가
		session.incrementAttemptCount();

		// 6. 인증코드 검증 (하드코딩: 111만 성공)
		if (TEST_VERIFICATION_CODE.equals(request.inputCode())) {
			// 인증 성공
			session.setStatus(VerificationStatus.VERIFIED);
			verificationSessions.put(request.transactionId(), session);

			log.info("테스트 인증 성공: transactionId={}, inputCode={}",
				request.transactionId(), request.inputCode());

			return createSuccessResponse(session);
		} else {
			// 인증 실패
			if (session.getAttemptCount() >= MAX_ATTEMPTS) {
				session.setStatus(VerificationStatus.FAILED);
			}
			verificationSessions.put(request.transactionId(), session);

			log.warn("테스트 인증 실패: transactionId={}, inputCode={}, attemptCount={}",
				request.transactionId(), request.inputCode(), session.getAttemptCount());

			String failMessage = session.getAttemptCount() >= MAX_ATTEMPTS
				? "최대 시도 횟수를 초과했습니다."
				: String.format("인증번호가 올바르지 않습니다. (남은 시도: %d회)",
				MAX_ATTEMPTS - session.getAttemptCount());

			return createFailureResponse(failMessage);
		}
	}

	/**
	 * 인증 성공 응답 생성
	 */
	private VerificationConfirmResDto createSuccessResponse(VerificationSession session) {
		return VerificationConfirmResDto.success("OPEN",

			TEST_CURRENCY_CODE,
			TEST_VERIFICATION_CODE,
			"DP001",
			LocalDate.now(),
			LocalDate.now().plusYears(1),
			ProductType.KRW_SAVINGS.name()

		);


	}

	/**
	 * 인증 실패 응답 생성
	 */
	private VerificationConfirmResDto createFailureResponse(String message) {
		return VerificationConfirmResDto.failure(message);
	}

}
