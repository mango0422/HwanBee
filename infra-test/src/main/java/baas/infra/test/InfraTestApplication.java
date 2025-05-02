package baas.infra.test;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "baas.infra") // infra 모듈의 빈을 읽을 수 있게!
public class InfraTestApplication {

    public static void main(String[] args) {
        SpringApplication.run(InfraTestApplication.class, args);
    }
}
