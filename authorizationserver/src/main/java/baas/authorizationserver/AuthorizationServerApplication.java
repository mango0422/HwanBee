package baas.authorizationserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(
		scanBasePackages = {
				"baas.member",
				"baas.authorizationserver"
		}
)
@EnableJpaRepositories(
		basePackages = {
				"baas.member.repository",
				"baas.authorizationserver.repository"
		}
)
@EntityScan(
		basePackages = {
				"baas.member.domain",
				"baas.authorizationserver.entity"       
		}
)
@EnableJpaAuditing
public class AuthorizationServerApplication {



	public static void main(String[] args) {
		SpringApplication.run(AuthorizationServerApplication.class, args);
	}

}
