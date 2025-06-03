package baas.account.service.account;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import baas.accountdomain.global.exception.account.InvalidPasswordException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountPasswordService {
	private final PasswordEncoder passwordEncoder;

	/**
	 * 계좌 비밀번호 암호화
	 * @param rawPassword 사용자 입력 비밀번호
	 * @return 암호화된 비밀번호
	 */
	public String encodePassword(String rawPassword) {
		if (rawPassword == null || rawPassword.isEmpty()) {
			throw new InvalidPasswordException();
		}
		return passwordEncoder.encode(rawPassword);
	}

	/**
	 * 계좌 비밀번호 검증
	 * @param rawPassword 사용자 입력 비밀번호
	 * @param encodedPassword 저장된 암호화 비밀번호
	 * @return 비밀번호 일치 여부
	 */
	public boolean verifyPassword(String rawPassword, String encodedPassword) {
		if (rawPassword == null || encodedPassword == null) {
			return false;
		}
		return passwordEncoder.matches(rawPassword, encodedPassword);
	}
}
