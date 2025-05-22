package baas.deposit.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateTimeUtil {

	private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	public static LocalDateTime toLocalDateTime(String dateTimeString) {
		try {
			return LocalDateTime.parse(dateTimeString, FORMATTER);
		} catch (DateTimeParseException e) {
			throw new IllegalArgumentException("Invalid datetime format: " + dateTimeString, e);
		}
	}
}
