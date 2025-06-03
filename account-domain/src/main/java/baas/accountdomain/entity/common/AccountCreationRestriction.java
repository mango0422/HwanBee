package baas.accountdomain.entity.common;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 계좌 생성 제한 엔티티
 * 계좌 생성 제한 정보를 관리
 * 계좌 생성 시, 특정 조건을 만족하지 않는 경우 계좌 생성을 제한
 */
@Entity
@Getter
@Table(name = "account_creation_restrictions")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AccountCreationRestriction {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "restriction_id")
	private Long restrictionId;

	@Column(nullable = false, unique = true)
	private Long userId;

	@Column(nullable = false)
	private LocalDate lastAccountCreatedDate;

	@Column(nullable = false)
	private LocalDate restrictionEndDate;

	/**
	 * 계좌 생성 제한 엔티티 생성자
	 * @param userId
	 * @param lastAccountCreatedAt
	 * @param restrictionEndAt
	 */
	@Builder
	public AccountCreationRestriction(Long userId, LocalDate lastAccountCreatedAt,
		LocalDate restrictionEndAt) {
		this.userId = userId;
		this.lastAccountCreatedDate = lastAccountCreatedAt;
		this.restrictionEndDate = restrictionEndAt;
	}

	public void setLastAccountCreatedDate(LocalDate lastAccountCreatedDate) {
		this.lastAccountCreatedDate = lastAccountCreatedDate;
	}

	public void setRestrictionEndAt(LocalDate restrictionEndDate) {
		this.restrictionEndDate = restrictionEndDate;
	}
}
