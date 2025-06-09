package baas.accountdomain.global.utils;


public class UserIdConverter {

	public static Long convert(String userIdHeader) {
		if (userIdHeader == null || userIdHeader.isBlank()) {
			throw new IllegalArgumentException("x-user-id 헤더가 비어있습니다.");
		}
		try {
			return Long.parseLong(userIdHeader);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("x-user-id 헤더는 Long으로 변환할 수 없습니다: " + userIdHeader, e);
		}
	}
}
