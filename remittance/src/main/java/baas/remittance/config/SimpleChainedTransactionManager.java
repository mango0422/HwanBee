package baas.remittance.config;

import org.springframework.lang.NonNull;
import org.springframework.transaction.HeuristicCompletionException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.TransactionStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * 여러 {@link PlatformTransactionManager} 를 합성(Chaining)하여
 * 한 번에 관리하도록 해 주는 TM 구현체.
 *
 * <ul>
 *   <li>getTransaction(): 전달된 순서대로 TM을 시작</li>
 *   <li>commit(): 앞에서부터 커밋 (예: [0]=JPA TM, [1]=Kafka TM → 순서대로 commit)</li>
 *   <li>           만약 중간에 예외가 나면, 아직 커밋되지 않은 뒤쪽 TM들은 전부 rollback하고
 *                  이미 커밋된 앞쪽 TM 들은 복구 불가능 상태(Heuristic)로 처리함</li>
 *   <li>rollback(): 역순으로 TM들을 rollback</li>
 * </ul>
 *
 * <p>주의: 이 구현체는 “부분 커밋(Heuristic)” 상태를 허용하며,
 *          커밋 도중 예외가 발생하면 {@link HeuristicCompletionException} 을 던집니다.</p>
 *
 * <p>응용: JPA + Kafka 같은 “DB → Kafka” 시나리오에서,
 *          DB 커밋과 Kafka 커밋을 최대한 묶어서 처리하려 할 때 사용할 수 있습니다.</p>
 */
public class SimpleChainedTransactionManager implements PlatformTransactionManager {

    private final List<PlatformTransactionManager> delegates;

    /**
     * @param tms 순서대로 커밋할 TM들. 예: [jpaTxManager, kafkaTxManager]
     */
    public SimpleChainedTransactionManager(PlatformTransactionManager... tms) {
        this.delegates = new ArrayList<>(List.of(tms));
    }

    /**
     * ① 전달된 TM들 각자 getTransaction(def) 호출 → 모두 트랜잭션 시작
     */
    @Override
    @NonNull
    public TransactionStatus getTransaction(TransactionDefinition definition) throws TransactionException {
        List<TransactionStatus> statuses = new ArrayList<>(delegates.size());
        for (PlatformTransactionManager tm : delegates) {
            TransactionStatus ts = tm.getTransaction(definition);
            statuses.add(ts);
        }
        return new MultiTransactionStatus(statuses);
    }

    /**
     * ② commit(): 0번 TM → 1번 TM → … 순서대로 commit
     *    만약 i번에서 예외 발생 시,
     *    2-1) 아직 commit하지 않은 뒤쪽 TM들(인덱스>i) 은 commit하지 않고 넘어감
     *    2-2) 인덱스 0~(i-1) 중 “아직 rollback되지 않은” 앞쪽 TM 들만
     *           역순으로 rollback 시도
     *    2-3) 맨 마지막에 HeuristicCompletionException 던져 “부분 커밋” 상태 알림
     */
    @Override
    public void commit(@NonNull TransactionStatus status) throws TransactionException {
        MultiTransactionStatus mts = (MultiTransactionStatus) status;
        RuntimeException firstException = null;

        List<TransactionStatus> statuses = mts.statuses;

        // 순서대로 commit: 0=JPA, 1=Kafka
        for (int i = 0; i < delegates.size(); i++) {
            PlatformTransactionManager tm = delegates.get(i);
            TransactionStatus ts = statuses.get(i);

            try {
                tm.commit(ts);
            } catch (RuntimeException ex) {
                firstException = ex;

                // 1) 이미 커밋된 앞쪽 TM(0~i-1)들은 역순으로 롤백
                for (int j = i - 1; j >= 0; j--) {
                    PlatformTransactionManager undoTm = delegates.get(j);
                    TransactionStatus undoTs = statuses.get(j);
                    try {
                        undoTm.rollback(undoTs);
                    } catch (RuntimeException ignore) {
                        // 이미 커밋되었거나 롤백 불가 상태
                    }
                }

                // 2) (중요) 아직 커밋되지 않은 뒤쪽 TM(i+1~end)들도 모두 롤백
                for (int k = delegates.size() - 1; k > i; k--) {
                    PlatformTransactionManager pendingTm = delegates.get(k);
                    TransactionStatus pendingTs = statuses.get(k);
                    try {
                        pendingTm.rollback(pendingTs);
                    } catch (RuntimeException ignore) {
                        // 이미 롤백되었거나, 에러 발생 시 모니터링 필요
                    }
                }
                break;
            }
        }

        if (firstException != null) {
            // https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/transaction/HeuristicCompletionException.html
            throw new HeuristicCompletionException(
                    HeuristicCompletionException.STATE_MIXED,
                    firstException
            );
        }
    }

    /**
     * ③ rollback(): 역순으로 TM들을 rollback
     */
    @Override
    public void rollback(@NonNull TransactionStatus status) throws TransactionException {
        MultiTransactionStatus mts = (MultiTransactionStatus) status;
        List<TransactionStatus> statuses = mts.statuses;

        for (int i = delegates.size() - 1; i >= 0; i--) {
            PlatformTransactionManager tm = delegates.get(i);
            TransactionStatus ts = statuses.get(i);
            try {
                tm.rollback(ts);
            } catch (RuntimeException ignore) {
                // 이미 롤백되었거나, 에러 발생했을 때 운영 모니터링 필요
            }
        }
    }

    /**
     * 내부용: 여러 TM의 TransactionStatus를 묶어 보관하는 상태 객체
     * <ul>
     *  <li>주의: TransactionStatus 인터페이스에는 savepoint 관련 메서드도 포함됨.</li>
     *  <li>       여기서는 “첫 번째 TM의 savepoint/상태”를 기준으로 위임 처리함.</li>
     * </ul>
     */
    private record MultiTransactionStatus(List<TransactionStatus> statuses) implements TransactionStatus {

    // =====================================================================
        // 아래 메서드들은 모두 “첫 번째 TM”의 상태를 기준으로 동작하거나,
        // 각각의 TransactionStatus 메서드를 위임(delegate)합니다.
        // 필요한 경우 모든 TM에 동일 호출을 전파할 수도 있습니다.
        // =====================================================================

        @Override
        public boolean isNewTransaction() {
            return statuses.get(0).isNewTransaction();
        }

        @Override
        public void setRollbackOnly() {
            statuses.forEach(TransactionStatus::setRollbackOnly);
        }

        @Override
        public boolean isRollbackOnly() {
            return statuses.get(0).isRollbackOnly();
        }

        @Override
        public void flush() {
            statuses.forEach(TransactionStatus::flush);
        }

        @Override
        public boolean isCompleted() {
            return statuses.get(0).isCompleted();
        }

        @Override
        public boolean hasSavepoint() {
            return statuses.get(0).hasSavepoint();
        }

        @Override
        @NonNull
        public Object createSavepoint() throws TransactionException {
            return statuses.get(0).createSavepoint();
        }

        @Override
        public void rollbackToSavepoint(@NonNull Object savepoint) throws TransactionException {
            statuses.get(0).rollbackToSavepoint(savepoint);
        }

        @Override
        public void releaseSavepoint(@NonNull Object savepoint) throws TransactionException {
            statuses.get(0).releaseSavepoint(savepoint);
        }
    }
}
