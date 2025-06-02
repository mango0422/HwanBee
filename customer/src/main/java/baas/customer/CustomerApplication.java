package baas.customer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(
		scanBasePackages = {
				"baas.member", "baas.customer"
		}
)
@EnableJpaRepositories(
		basePackages = "baas.member.repository"
)
@EntityScan(
		basePackages = "baas.member.domain"
)
@EnableJpaAuditing
@ComponentScan(basePackages = {"baas.common", "baas.customer"})
public class CustomerApplication {

	public static void main(String[] args) {
		SpringApplication.run(CustomerApplication.class, args);
	}

}
