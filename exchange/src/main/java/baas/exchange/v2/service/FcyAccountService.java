package baas.exchange.v2.service;

import baas.accountdomain.entity.fcy.FcyAccount;
import baas.accountdomain.repository.fcy.FcyAccountRepository;
import baas.exchange.v2.exception.ExchangeErrorCode;
import baas.exchange.v2.exception.ExchangeErrorException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class FcyAccountService {

    private final FcyAccountRepository fcyAccountRepository;

    @Transactional(transactionManager = "fcyTransactionManager")
    public void credit(String accountId, BigDecimal amount) {
        FcyAccount fcyAccount = fcyAccountRepository.findByAccountNumber(accountId)
                .orElseThrow(() -> new ExchangeErrorException(ExchangeErrorCode.ACCOUNT_NOT_FOUND));

        fcyAccount.credit(fcyAccount.getBalance().add(amount));
        fcyAccountRepository.save(fcyAccount);
    }
}
