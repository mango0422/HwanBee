package baas.accountdomain.repository.common;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import baas.accountdomain.entity.product.ProductTerm;

public interface ProductTermRepository extends JpaRepository<ProductTerm, Long> {

	/**
	 * 특정 상품에 연결된 모든 약관 정보를 조회
	 */
	@Query("SELECT pt FROM ProductTerm pt JOIN FETCH pt.term WHERE pt.productId = :productId")
	List<ProductTerm> findAllByProductId(@Param("productId") Long productId);
}

