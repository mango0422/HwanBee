package baas.remittance.config;

import baas.grpc.account.deposit.DepositServiceGrpc;
import baas.grpc.account.withdrawal.WithdrawServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcClientConfig {

    @Bean
    public ManagedChannel depositChannel(
            @Value("${spring.grpc.deposit.host}") String host,
            @Value("${spring.grpc.deposit.port}") int port) {
        return ManagedChannelBuilder
                .forAddress(host, port)
                .usePlaintext() // TODO: mTLS로 전환 예정
                .build();
    }

    @Bean
    public DepositServiceGrpc.DepositServiceStub depositStub(ManagedChannel depositChannel) {
        return DepositServiceGrpc.newStub(depositChannel);
    }

    @Bean
    public ManagedChannel withdrawChannel(
            @Value("${spring.grpc.withdraw.host}") String host,
            @Value("${spring.grpc.withdraw.port}") int port) {
        return ManagedChannelBuilder
                .forAddress(host, port)
                .usePlaintext()
                .build();
    }

    @Bean
    public WithdrawServiceGrpc.WithdrawServiceStub withdrawStub(ManagedChannel withdrawChannel) {
        return WithdrawServiceGrpc.newStub(withdrawChannel);
    }
}
