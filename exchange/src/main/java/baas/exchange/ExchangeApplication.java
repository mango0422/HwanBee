package baas.exchange;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;


@EnableJpaAuditing
@EntityScan(basePackages = {"baas.common", "baas.exchange", "baas.account-domain"})
@SpringBootApplication(scanBasePackages = {
        "baas.exchange",
        "baas.accountdomain"

}, exclude = {DataSourceAutoConfiguration.class})
// 컴포넌트 스캔 대상 패키지 설정
@EnableAsync(proxyTargetClass = true)
public class ExchangeApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExchangeApplication.class, args);
    }

}
