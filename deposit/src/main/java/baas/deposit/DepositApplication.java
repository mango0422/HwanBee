package baas.deposit;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class DepositApplication {
    public static void main(String[] args) {
        org.springframework.boot.SpringApplication.run(DepositApplication.class, args);
    }
}
