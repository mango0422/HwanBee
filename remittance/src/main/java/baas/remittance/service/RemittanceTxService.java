package baas.remittance.service;

import java.math.BigDecimal;

import baas.grpc.account.deposit.DepositResponse;
import baas.grpc.account.withdrawal.WithdrawResponse;
import baas.remittance.client.grpc.DepositGrpcClient;
import baas.remittance.client.grpc.WithdrawGrpcClient;
import baas.remittance.config.RemittanceProperties;
import baas.remittance.global.exception.RemittanceException;
import baas.remittance.service.cache.RemittanceCache;
import baas.infra.core.EventPublisher;
import baas.remittance.service.command.RemittanceCommand;
import baas.remittance.service.event.RemittanceEvent;
import baas.remittance.entity.Currency;
import baas.remittance.entity.RemittanceTransaction;
import baas.remittance.entity.RemittanceStatus;
import baas.remittance.repository.RemittanceTransactionRepository;
import baas.remittance.service.orchestration.RemittanceStatusUpdater;
import baas.remittance.service.orchestration.StepEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class RemittanceTxService {

    private final EventPublisher<RemittanceEvent> eventPublisher; // KafkaEventPublisher 빈
    private final RemittanceCache remittanceCache;                // Redis 캐시
    private final RemittanceTransactionRepository repo;           // JPA
    private final RemittanceStatusUpdater statusUpdater;          // 상태 전이 헬퍼
    private final RemittanceProperties props;                     // TTL 값을 불러오기 위해 추가




    private final DepositGrpcClient depositGrpc;

    private final WithdrawGrpcClient withdrawGrpc;
    /** 송금 트랜잭션 시작 & 상태 이벤트 발행 */
    @Transactional(transactionManager = "remitChainedTx")
    public void remit(RemittanceCommand cmd) {
        /* 1. Idempotency – Redis 캐시 */
        if (remittanceCache.existsTx(cmd.clientTransactionId())) {
            throw new RemittanceException.DuplicateTransactionException();
        }

        /* 2. DB 저장 (status=PENDING) */
        RemittanceTransaction tx = RemittanceTransaction.builder()
            .transactionId(cmd.transactionId())
            .fromAccountNumber(cmd.fromAccountNumber())
            .toAccountNumber(cmd.toAccountNumber())
            .amount(cmd.amount())
            .currency(Currency.valueOf(cmd.currency()))
            .description(cmd.description())
            .status(RemittanceStatus.PENDING)
            .build();
        repo.save(tx);
        // TTL을 props에서 가져온 뒤, saveTx 호출
        remittanceCache.saveTx(cmd.clientTransactionId(), props.getIdempotencyTtl().getSeconds());




        eventPublisher.publish("remittance.status",
            new RemittanceEvent(
                cmd.transactionId(),
                cmd.clientTransactionId(),
                RemittanceStatus.PENDING.name(),
                cmd.fromAccountNumber(),
                cmd.toAccountNumber(),
                cmd.amount(),
                cmd.currency()

            ));





    }


    @Transactional(transactionManager = "transactionManager")
    public void remitSync(RemittanceCommand cmd) {
        // 1. 송금 트랜잭션 초기화
        initializeRemittanceTransaction(cmd);

        try {
            // 2. 출금 처리
            processWithdrawal(cmd);

            // 3. 입금 처리
            processDeposit(cmd);

            // 4. 최종 완료 처리
            completeRemittance(cmd);

        } catch (Exception e) {
            // 5. 실패 처리
            handleRemittanceFailure(cmd, e);
            throw e;
        }
    }


    /**
     * 송금 트랜잭션 초기화
     */
    private void initializeRemittanceTransaction(RemittanceCommand cmd) {
        // 1. Idempotency 체크
        if (remittanceCache.existsTx(cmd.clientTransactionId())) {
            throw new RemittanceException.DuplicateTransactionException();
        }

        // 2. DB 저장 (status=PENDING)
        RemittanceTransaction tx = RemittanceTransaction.builder()
            .transactionId(cmd.transactionId())
            .clientTransactionId(cmd.clientTransactionId())
            .fromAccountNumber(cmd.fromAccountNumber())
            .toAccountNumber(cmd.toAccountNumber())
            .amount(cmd.amount())
            .currency(Currency.valueOf(cmd.currency()))
            .description(cmd.description())
            .status(RemittanceStatus.PENDING)
            .build();
        repo.save(tx);

        // 3. Redis 캐시 저장
        remittanceCache.saveTx(cmd.clientTransactionId(), props.getIdempotencyTtl().getSeconds());

        log.info("송금 트랜잭션 초기화 완료: txId={}", cmd.transactionId());
    }

    /**
     * 출금 처리
     */
    private void processWithdrawal(RemittanceCommand cmd) {
        log.info("출금 처리 시작: txId={}, fromAccount={}, amount={}",
            cmd.transactionId(), cmd.fromAccountNumber(), cmd.amount());

        // 상태 변경: PENDING → WITHDRAWAL_PROCESSING
        statusUpdater.advance(cmd.transactionId(), cmd.clientTransactionId(), StepEvent.WITHDRAW_REQUESTED);

        // 출금 서비스 호출
        WithdrawResponse wr = withdrawGrpc.withdraw(
            cmd.transactionId(),
            cmd.fromAccountNumber(),
            cmd.amount(),
            cmd.currency()
        );

        if (!wr.getSuccess()) {
            log.error("출금 실패: txId={}, message={}", cmd.transactionId(), wr.getResultMessage());
            throw new IllegalStateException("출금 실패: " + wr.getResultMessage());
        }

        // 상태 변경: WITHDRAWAL_PROCESSING → WITHDRAWN
        statusUpdater.advance(cmd.transactionId(), cmd.clientTransactionId(), StepEvent.WITHDRAW_SUCCESS);

        log.info("출금 처리 완료: txId={}, withdrawalId={}", cmd.transactionId(), wr.getTransactionId());
    }

    /**
     * 입금 처리
     */
    private void processDeposit(RemittanceCommand cmd) {
        log.info("입금 처리 시작: txId={}, toAccount={}, amount={}",
            cmd.transactionId(), cmd.toAccountNumber(), cmd.amount());

        // 상태 변경: WITHDRAWN → DEPOSIT_PROCESSING
        statusUpdater.advance(cmd.transactionId(), cmd.clientTransactionId(), StepEvent.DEPOSIT_REQUESTED);

        // 입금 서비스 호출
        DepositResponse dr = depositGrpc.deposit(
            cmd.transactionId(),
            cmd.toAccountNumber(),
            cmd.amount(),
            cmd.currency()
        );

        if (!dr.getSuccess()) {
            log.error("입금 실패: txId={}, message={}", cmd.transactionId(), dr.getResultMessage());
            throw new IllegalStateException("입금 실패: " + dr.getResultMessage());
        }

        // 상태 변경: DEPOSIT_PROCESSING → DEPOSITED
        statusUpdater.advance(cmd.transactionId(), cmd.clientTransactionId(), StepEvent.DEPOSIT_SUCCESS);

        log.info("입금 처리 완료: txId={}, depositId={}", cmd.transactionId(), dr.getTransactionId());
    }

    /**
     * 송금 완료 처리
     */
    private void completeRemittance(RemittanceCommand cmd) {
        log.info("송금 완료 처리: txId={}", cmd.transactionId());

        // 상태 변경: DEPOSITED → SUCCESS
        statusUpdater.advance(cmd.transactionId(), cmd.clientTransactionId(), StepEvent.SAGA_SUCCEEDED);

        // 성공 시 캐시에서 제거
        remittanceCache.delete(cmd.clientTransactionId());

        log.info("송금 트랜잭션 완료: txId={}", cmd.transactionId());
    }

    /**
     * 송금 실패 처리
     */
    private void handleRemittanceFailure(RemittanceCommand cmd, Exception originalException) {
        log.error("송금 실패 처리 시작: txId={}, error={}", cmd.transactionId(), originalException.getMessage());

        try {
            // 상태 변경: 현재상태 → FAILED
            statusUpdater.advance(cmd.transactionId(), cmd.clientTransactionId(), StepEvent.SAGA_FAILED);
            log.info("실패 상태 업데이트 완료: txId={}", cmd.transactionId());

        } catch (Exception statusUpdateException) {
            log.error("상태 업데이트 실패: txId={}, error={}",
                cmd.transactionId(), statusUpdateException.getMessage());
        }

        // 실패 시에도 캐시에서 제거 (재시도 허용)
        try {
            remittanceCache.delete(cmd.clientTransactionId());
            log.info("실패 시 캐시 정리 완료: txId={}", cmd.transactionId());
        } catch (Exception cacheException) {
            log.error("캐시 정리 실패: txId={}, error={}",
                cmd.transactionId(), cacheException.getMessage());
        }

        log.error("송금 처리 최종 실패: txId={}, originalError={}",
            cmd.transactionId(), originalException.getMessage());
    }

    /** 출금 완료 콜백 → Kafka & Redis 상태 전이 */
    @Transactional
    public void markWithdrawn(String txId) {
        RemittanceTransaction tx = repo.findById(txId).orElseThrow();
        statusUpdater.advance(txId, tx.getClientTransactionId(),StepEvent.WITHDRAW_SUCCESS);



        /*
        eventPublisher.publish(
                "remittance.status",
                new RemittanceEvent(
                        txId,
                        RemittanceStatus.WITHDRAWN.name(),
                        tx.getFromAccountNumber(),
                        tx.getToAccountNumber(),
                        tx.getAmount()
                )
        );

         */
    }

    @Transactional(transactionManager = "remitChainedTx")
    public void markWithdrawProcessing(String txId) {
        RemittanceTransaction tx = repo.findById(txId).orElseThrow();
        statusUpdater.advance(txId, tx.getClientTransactionId(), StepEvent.WITHDRAW_STARTED);
        /*

        eventPublisher.publish("remittance.status",
                new RemittanceEvent(txId,
                        RemittanceStatus.WITHDRAWAL_PROCESSING.name(),
                        tx.getFromAccountNumber(),
                        tx.getToAccountNumber(),
                        tx.getAmount()));

         */
    }

    /** 입금 완료 콜백 */
    @Transactional(transactionManager = "remitChainedTx")
    public void markDeposited(String txId) {

        RemittanceTransaction tx = repo.findById(txId).orElseThrow();
        statusUpdater.advance(txId, tx.getClientTransactionId(),StepEvent.DEPOSIT_SUCCESS);
        remittanceCache.delete(tx.getClientTransactionId()); // Redis 캐시에서 삭제
        /*

        eventPublisher.publish(
                "remittance.status",
                new RemittanceEvent(
                        txId,
                        RemittanceStatus.DEPOSITED.name(),
                        tx.getFromAccountNumber(),
                        tx.getToAccountNumber(),
                        tx.getAmount()
                )
        );

         */
    }

    @Transactional(transactionManager = "remitChainedTx")
    public void markDepositProcessing(String txId) {
        RemittanceTransaction tx = repo.findById(txId).orElseThrow();
        statusUpdater.advance(txId, tx.getClientTransactionId(), StepEvent.DEPOSIT_STARTED);


        /*
        eventPublisher.publish("remittance.status",
                new RemittanceEvent(txId,
                        RemittanceStatus.DEPOSIT_PROCESSING.name(),
                        tx.getFromAccountNumber(),
                        tx.getToAccountNumber(),
                        tx.getAmount()));

         */
    }

    /** 실패 & 보상 */
    @Transactional(transactionManager = "remitChainedTx")
    public void markFailed(String txId, String reason) {
        RemittanceTransaction tx = repo.findById(txId).orElseThrow();
        tx.markAsFailed(reason);
/*
        eventPublisher.publish(
                "remittance.status",
                new RemittanceEvent(
                        txId,
                        RemittanceStatus.FAILED.name(),
                        tx.getFromAccountNumber(),
                        tx.getToAccountNumber(),
                        tx.getAmount()
                )
        );

 */

        remittanceCache.delete(tx.getClientTransactionId()); // Redis 캐시에서 삭제
    }
}
