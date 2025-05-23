package baas.accountdomain.repository.common;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import baas.accountdomain.entity.product.Product;
import baas.accountdomain.entity.product.Term;

public interface ProductRepository extends JpaRepository<Product, Long> {
	/**
	 * 상품 코드로 상품 조회
	 * @param productCode 상품 코드
	 * @return 상품 정보
	 */
	@Query("SELECT p FROM Product p LEFT JOIN FETCH p.currencyFees WHERE p.productCode = :productCode")
	Optional<Product> findByProductCode(@Param("productCode") String productCode);
}
