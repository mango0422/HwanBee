package baas.withdrawal.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateTimeUtil {
	private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
	private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

	public static LocalDateTime toLocalDateTime(String dateTimeString) {
		if (dateTimeString == null || dateTimeString.trim().isEmpty()) {
			return null;
		}

		try {
			// ISO 8601 형식 먼저 시도 (2025-06-04T11:25:00)
			return LocalDateTime.parse(dateTimeString, ISO_FORMATTER);
		} catch (DateTimeParseException e1) {
			try {
				// 기존 형식으로 재시도 (2025-06-04 11:25:00)
				return LocalDateTime.parse(dateTimeString, FORMATTER);
			} catch (DateTimeParseException e2) {
				throw new IllegalArgumentException("Invalid datetime format: " + dateTimeString +
					". Expected formats: yyyy-MM-ddTHH:mm:ss or yyyy-MM-dd HH:mm:ss", e2);
			}
		}
	}
}
