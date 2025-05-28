package baas.remittance.global.config;

import baas.grpc.account.deposit.DepositServiceGrpc;
import baas.grpc.account.withdrawal.WithdrawServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import jakarta.annotation.PreDestroy;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcClientConfig {

    private ManagedChannel depositChannel;
    private ManagedChannel withdrawChannel;

    @Bean
    public ManagedChannel depositChannel(
            @Value("${spring.grpc.deposit.host}") String host,
            @Value("${spring.grpc.deposit.port}") int port) {
        this.depositChannel = ManagedChannelBuilder
                .forAddress(host, port)
                .usePlaintext() // TODO: mTLS로 전환 예정
                .build();
        return this.depositChannel;
    }

    @Bean
    public DepositServiceGrpc.DepositServiceBlockingStub depositBlockStub(ManagedChannel depositChannel) {
        return DepositServiceGrpc.newBlockingStub(depositChannel);
    }

    @Bean
    public ManagedChannel withdrawChannel(
            @Value("${spring.grpc.withdraw.host}") String host,
            @Value("${spring.grpc.withdraw.port}") int port) {
        this.withdrawChannel = ManagedChannelBuilder
                .forAddress(host, port)
                .usePlaintext() // TODO: mTLS로 전환 예정
                .build();
        return this.withdrawChannel;
    }

    @Bean
    public WithdrawServiceGrpc.WithdrawServiceBlockingStub withdrawBlockStub(ManagedChannel withdrawChannel) {
        return WithdrawServiceGrpc.newBlockingStub(withdrawChannel);
    }

    @PreDestroy
    public void shutdownChannels() {
        try {
            if (depositChannel != null && !depositChannel.isShutdown()) {
                depositChannel.shutdown().awaitTermination(3, TimeUnit.SECONDS);
            }
            if (withdrawChannel != null && !withdrawChannel.isShutdown()) {
                withdrawChannel.shutdown().awaitTermination(3, TimeUnit.SECONDS);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
