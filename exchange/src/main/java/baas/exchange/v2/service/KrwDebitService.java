package baas.exchange.v2.service;

import baas.exchange.v2.domain.EventType;
import baas.exchange.v2.dto.ExchangeEvent;
import baas.infra.core.EventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class KrwDebitService {

    private final KrwAccountService krwAccountService;   // 실제 원화 계좌 차감 로직
    private final FcyLogService fcyLogService;           // FCY 로그 + 이벤트를 담당
    private final EventPublisher<ExchangeEvent> eventPublisher;

    /**
     * @Transactional("krwTransactionManager")
     * - 커밋 시 → afterCommit()가 호출되어 FCY log + 이벤트 발행 (saveFcySuccessLogAndPublishEvent)
     * - 롤백 시 → afterCompletion(STATUS_ROLLED_BACK) 호출되어 FCY error log + retry 이벤트
     */
    @Transactional("krwTransactionManager")
    public void debitKrwAndRegisterCallbacks(
            String sagaId,
            String krwAccount,
            String fcyAccount,
            BigDecimal krwAmount,
            BigDecimal fxRate
    ) {
        // 1) 실제 원화 계좌 차감
        krwAccountService.debit(krwAccount, krwAmount);

        // 2) KRW 트랜잭션 커밋/롤백 시점에 실행할 콜백 등록
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                // 커밋 성공 → FCY DB에 “차감 완료 로그” + 메인 토픽으로 “KRW_DEBITED” 이벤트 발행
                fcyLogService.saveFcySuccessLogAndPublishEvent(
                        sagaId, krwAccount, fcyAccount, krwAmount, fxRate
                );
            }

            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    // 롤백 → FCY DB에 “차감 실패 로그” + 지연 토픽으로 “KRW_DEBITED(retryCount=1)” 이벤트
                    fcyLogService.saveFcyErrorLogAndPublishRetryEvent(
                            sagaId, krwAccount, fcyAccount, krwAmount, fxRate
                    );
                }
            }
        });
    }
}
