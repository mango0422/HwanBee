package baas.account.service.account;

import java.util.List;

import org.springframework.stereotype.Service;

import baas.accountdomain.entity.product.ProductTerm;
import baas.accountdomain.entity.product.Term;
import baas.accountdomain.repository.common.ProductTermRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserTermAgreementService {
	private final ProductTermRepository productTermRepository;

	public void checkTermAgreements(Long userId, Long productId, List<Long> agreedTermIds) {
		log.debug("사용자 약관 동의 저장: userId={}, productId={}, termAgreements={}",
			userId, productId, agreedTermIds);

		// 1. 해당 상품에 연결된 전체 약관 조회
		List<ProductTerm> productTerms = productTermRepository.findAllByProductId(productId);
		// 1-1. Term 객체 추출
		List<Term> terms = productTerms.stream()
			.map(ProductTerm::getTerm)
			.toList();

		// 2. 필수 약관만 필터링
		List<Long> requiredTermIds = terms.stream()
			.filter(Term::isRequired)
			.map(Term::getTermId)
			.toList();

		// 3. 필수 약관에 모두 동의했는지 검증
		boolean allRequiredAgreed = agreedTermIds.containsAll(requiredTermIds);
		if (!allRequiredAgreed) {
			throw new IllegalArgumentException("모든 필수 약관에 동의해야 합니다.");
		}

	}

}
