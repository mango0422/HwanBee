package baas.exchange.v2.service;

import baas.accountdomain.entity.krw.KrwAccount;
import baas.accountdomain.repository.krw.KrwAccountRepository;
import baas.exchange.v2.exception.ExchangeErrorCode;
import baas.exchange.v2.exception.ExchangeErrorException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class KrwAccountService {

    private final KrwAccountRepository krwAccountRepository;

    @Transactional(transactionManager = "krwTransactionManager")
    public void credit(String accountId, BigDecimal amount) {
        KrwAccount krwAccount = krwAccountRepository.findByAccountNumber(accountId)
                .orElseThrow(() -> new ExchangeErrorException(ExchangeErrorCode.ACCOUNT_NOT_FOUND));
        krwAccount.credit(krwAccount.getBalance().add(amount));
        krwAccountRepository.save(krwAccount);
    }

    @Transactional(transactionManager = "krwTransactionManager")
    public void debit(String accountId, BigDecimal amount) {
        KrwAccount krwAccount = krwAccountRepository.findByAccountNumber(accountId)
                .orElseThrow(() -> new ExchangeErrorException(ExchangeErrorCode.ACCOUNT_NOT_FOUND));
        if (krwAccount.getBalance().compareTo(amount) < 0) {
            throw new ExchangeErrorException(ExchangeErrorCode.ACCOUNT_NOT_MINUS);
        }
        krwAccount.debit(krwAccount.getBalance().subtract(amount));
        krwAccountRepository.save(krwAccount);

    }
}
