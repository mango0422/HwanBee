package baas.accountdomain.entity.common;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum AccountStatus {
	OPEN("계좌 개설"),
	SUSPENDED("계좌 정지"),
	INACTIVE("계좌 동결"),
	CLOSED("계좌 해지");

	private final String description;

	private static final Map<String, AccountStatus> NAME_MAP = Stream.of(values())
		.collect(Collectors.toMap(
			status -> status.name().toUpperCase(),
			status -> status
		));

	private static final Map<String, AccountStatus> DESCRIPTION_MAP = Stream.of(values())
		.collect(Collectors.toMap(
			AccountStatus::getDescription,
			status -> status
		));

	AccountStatus(String description) {
		this.description = description;
	}

	public String getDescription() {
		return description;
	}

	public static AccountStatus fromName(String name) {
		if (name == null) {
			throw new IllegalArgumentException("Name must not be null");
		}
		AccountStatus status = NAME_MAP.get(name.toUpperCase());
		if (status == null) {
			throw new IllegalArgumentException("No AccountStatus with name [" + name + "]");
		}
		return status;
	}

	public static AccountStatus fromDescription(String description) {
		if (description == null) {
			throw new IllegalArgumentException("Description must not be null");
		}
		AccountStatus status = DESCRIPTION_MAP.get(description);
		if (status == null) {
			throw new IllegalArgumentException("No AccountStatus with description [" + description + "]");
		}
		return status;
	}
}
