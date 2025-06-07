package baas.remittance.config;

import jakarta.persistence.EntityManagerFactory;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.transaction.KafkaTransactionManager;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * DB + Kafka Exactly-Once Tx 구성
 * 1) Tx 생산자 팩토리 (id-prefix 지정)
 * 2) KafkaTransactionManager
 * 3) DB(JPA) + Kafka 묶는 ChainedTxManager
 */
@Configuration
public class RemittanceKafkaTxConfig {

    /* ① 트랜잭션 ProducerFactory */
    @Bean("txProducerFactory")
    public ProducerFactory<String, Object> txProducerFactory(KafkaProperties props) {
        var cfg = new java.util.HashMap<>(props.buildProducerProperties());
        cfg.put(ProducerConfig.TRANSACTIONAL_ID_CONFIG,
                props.getProducer().getTransactionIdPrefix() + System.nanoTime());
        return new DefaultKafkaProducerFactory<>(cfg);
    }

    /* ② Kafka TxManager */
    @Bean
    public KafkaTransactionManager<String, Object> kafkaTxManager(
            @Qualifier("txProducerFactory") ProducerFactory<String, Object> pf) {
        return new KafkaTransactionManager<>(pf);
    }

    /* ③ JPA TxManager 수동 등록(확실) */
    @Bean
    public PlatformTransactionManager jpaTxManager(EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }

    /* ④ DB + Kafka 묶는 ChainedTxManager (spring-data-commons) */
    @Bean("remitChainedTx")
    public PlatformTransactionManager remitChainedTx(
            @Qualifier("jpaTxManager") PlatformTransactionManager jpaTm,
            KafkaTransactionManager<String, Object> kafkaTm) {

        return new SimpleChainedTransactionManager(jpaTm, kafkaTm);
    }

    @Bean("transactionManager")
    @Primary
    public PlatformTransactionManager transactionManager(EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
