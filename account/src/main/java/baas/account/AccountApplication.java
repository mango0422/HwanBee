package baas.account;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * BaaS(Banking as a Service) 계좌 서비스의 메인 애플리케이션 클래스
 */
@EnableJpaAuditing
@EntityScan(basePackages = {"baas.common", "baas.account", "baas.account-domain"}) // JPA 엔티티 스캔 범위 설정
@SpringBootApplication(scanBasePackages = {
	"baas.account",
	"baas.accountdomain"         // 공통 엔티티

}, exclude = {DataSourceAutoConfiguration.class})
 // 컴포넌트 스캔 대상 패키지 설정
@EnableAsync(proxyTargetClass = true)             // 비동기 처리 기능 활성화 (클래스 기반 프록시 사용)
public class AccountApplication {

	/**
	 * 애플리케이션 시작점
	 *
	 * @param args 명령행 인자
	 */
	public static void main(String[] args) {
		SpringApplication.run(AccountApplication.class, args);
	}
}
