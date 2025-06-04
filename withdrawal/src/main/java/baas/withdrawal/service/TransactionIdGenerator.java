package baas.withdrawal.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

public class TransactionIdGenerator {
	private static final String WIT_PREFIX = "WIT"; // 출금 서비스용


	private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");
	private static final AtomicInteger SEQUENCE = new AtomicInteger(1);


	// 입금 서비스용 ID 생성
	public static String generateWithdrawTxId() {
		return generateTxId(WIT_PREFIX);
	}

	private static String generateTxId(String prefix) {
		String date = LocalDate.now().format(DATE_FORMAT);
		String sequence = String.format("%06d", SEQUENCE.getAndIncrement() % 1_000_000);
		return String.format("%s-%s-%s", prefix, date, sequence);
	}
}
