package baas.infra.test;

import baas.infra.kafka.KafkaEventPublisher;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.utils.KafkaTestUtils;

import java.util.Collections;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class InfraTestApplicationTests {

    @Autowired
    private KafkaEventPublisher<String> publisher;  // ✅ 직접 주입받음

    @Test
    void kafkaPublishTest() {
        String topic = "test-topic";
        String message = "hello-kafka";

        publisher.publish(topic, message);  // ✅ 직접 new 하지 않고, 주입된 publisher 사용

        Map<String, Object> consumerProps = KafkaTestUtils.consumerProps("testGroup", "true", "localhost:9092");
        KafkaConsumer<String, String> consumer = new KafkaConsumer<>(consumerProps);
        consumer.subscribe(Collections.singletonList(topic));

        ConsumerRecord<String, String> record = KafkaTestUtils.getSingleRecord(consumer, topic);

        assertThat(record.value()).isEqualTo(message);
    }
}
