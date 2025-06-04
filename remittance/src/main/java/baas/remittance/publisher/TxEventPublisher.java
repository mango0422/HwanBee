package baas.remittance.publisher;

import baas.infra.core.EventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.CompletableFuture;

/**
 * Kafka Exactly-Once 비동기 발행기.
 * DB + Kafka Chained Tx 경계 안에서 executeInTransaction 호출.
 */
@Primary            // EventPublisher 주입 시 우선권
@Component
@RequiredArgsConstructor
public class TxEventPublisher<T> implements EventPublisher<T> {

    private final KafkaTemplate<String, Object> txKafkaTemplate;

    @Override
    @Transactional(transactionManager = "remitChainedTx")   // DB+Kafka 원자 커밋
    public void publish(String topic, T payload) {

        txKafkaTemplate.executeInTransaction(kt -> {
            CompletableFuture<SendResult<String, Object>> fut = kt.send(topic, payload);
            // 예외 전파 = Tx Rollback
            fut.join();
            return null;
        });
    }
}
