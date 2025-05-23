package baas.accountdomain.entity.product;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 약관 마스터 엔티티
 */
@Entity
@Table(name = "terms")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Term {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "term_id")
	private Long termId;

	@Column(name = "term_code", nullable = false, unique = true, length = 50)
	private String termCode;

	@Column(name = "term_name", nullable = false, length = 100)
	private String termName;

	@Column(name = "term_content", nullable = false, columnDefinition = "TEXT")
	private String termContent;

	@Column(name = "is_required")
	private Boolean isRequired = true;

	@Column(name = "version", nullable = false, length = 20)
	private String version;

	@Column(name = "effective_from", nullable = false)
	private LocalDate effectiveFrom;

	@Column(name = "effective_to")
	private LocalDate effectiveTo;

	@OneToMany(mappedBy = "term", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<ProductTerm> productTerms = new ArrayList<>();

	@Enumerated(EnumType.STRING)
	@Column(name = "term_type", nullable = false, length = 50)
	private TermType termType;



	/**
	 * 약관 마스터 엔티티 생성자
	 * @param termCode
	 * @param termName
	 * @param termType
	 * @param termContent
	 * @param isRequired
	 * @param version
	 * @param effectiveFrom
	 * @param effectiveTo
	 */
	@Builder
	public Term(String termCode, String termName, TermType termType, String termContent, Boolean isRequired,
		String version, LocalDate effectiveFrom, LocalDate effectiveTo) {
		this.termCode = termCode;
		this.termName = termName;
		this.termType = termType;
		this.termContent = termContent;
		this.isRequired = isRequired;
		this.version = version;
		this.effectiveFrom = effectiveFrom;
		this.effectiveTo = effectiveTo;
	}

	/**
	 * 약관이 현재 유효한지 확인
	 * @return 유효 여부
	 */
	public boolean isEffective() {
		LocalDate now = LocalDate.now();
		boolean afterEffectiveFrom = now.isAfter(effectiveFrom) || now.isEqual(effectiveFrom);
		boolean beforeEffectiveTo = effectiveTo == null || now.isBefore(effectiveTo);
		return afterEffectiveFrom && beforeEffectiveTo;
	}

	/**
	 * 약관이 필수 동의 항목인지 확인
	 * @return 필수 동의 여부
	 */
	public boolean isRequired() {
		return Boolean.TRUE.equals(this.isRequired);
	}

	/**
	 * 약관 유형이 유효한지 검증
	 */
	@PrePersist
	@PreUpdate
	public void validateTermType() {
		if (termType == null) {
			throw new IllegalArgumentException("약관 유형은 필수입니다.");
		}
	}
}
