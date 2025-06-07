package baas.remittance.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import baas.remittance.dto.request.RemittanceHistoryReqDto;
import baas.remittance.dto.response.RemittanceHistoryResDto;
import baas.remittance.repository.RemittanceTransactionRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RemittanceQueryService {
	private final RemittanceTransactionRepository remittanceTransactionRepository;


	@Transactional(transactionManager = "transactionManager", readOnly = true)
	public List<RemittanceHistoryResDto> getHistory(RemittanceHistoryReqDto request) {
		return remittanceTransactionRepository.findSuccessfulTransactionsByAccount(request.accountNumber()).stream()
			.map(tx -> RemittanceHistoryResDto.fromEntity(tx, request.accountNumber()))
			.toList();
	}
}
