package baas.accountdomain.repository.common;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import baas.accountdomain.entity.product.Product;
import baas.accountdomain.entity.product.Term;

public interface ProductRepository extends JpaRepository<Product, Long> {

	/**
	 * 상품 코드로 조회
	 */
	Optional<Product> findByProductCode(String productCode);

	/**
	 * 상품 ID로 조회
	 */
	List<Term> findByProductId(Long productId);
}
