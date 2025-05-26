package baas.accountdomain.entity.product;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 상품-약관 연결 엔티티
 * 상품과 약관 간의 다대다 관계를 관리
 */
@Entity
@Getter
@Table(name = "product_terms", uniqueConstraints = {
	@UniqueConstraint(columnNames = {"product_id", "term_id"})
})
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductTerm {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "product_term_id")
	private Long productTermId;

	@Column(name = "product_id", nullable = false)
	private Long productId;

	@Column(name = "term_id", nullable = false)
	private Long termId;

	@Column(name = "display_order", nullable = false)
	private Integer displayOrder;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "product_id", insertable = false, updatable = false)
	private Product product;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "term_id", insertable = false, updatable = false)
	private Term term;

	/**
	 * 상품-약관 연결 생성
	 * @param productId 상품 ID
	 * @param termId 약관 ID
	 * @param displayOrder 표시 순서
	 */
	@Builder
	public ProductTerm(Long productId, Long termId, Integer displayOrder) {
		this.productId = productId;
		this.termId = termId;
		this.displayOrder = displayOrder;
	}
}
