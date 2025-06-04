package baas.deposit;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableJpaAuditing
@EntityScan(basePackages = {"baas.common", "baas.deposit", "baas.account-domain"}) // JPA 엔티티 스캔 범위 설정
@SpringBootApplication(scanBasePackages = {
    "baas.common",
    "baas.deposit",
    "baas.accountdomain"         // 공통 엔티티

}, exclude = {DataSourceAutoConfiguration.class})
// 컴포넌트 스캔 대상 패키지 설정
@EnableAsync(proxyTargetClass = true)             // 비동기 처리 기능 활성화 (클래스 기반 프록시 사용)
public class DepositApplication {
    public static void main(String[] args) {
        org.springframework.boot.SpringApplication.run(DepositApplication.class, args);
    }
}
