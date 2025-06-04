package baas.withdrawal.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

// deposit 모듈의 설정
@Configuration
@ConfigurationProperties(prefix = "baas.withdrawal")
@Data
public class WithdrawalModuleProperties {
	private Database database;
	private Client client;

	@Data
	public static class Database {
		private String url;
		private String username;
		private String password;
	}

	@Data
	public static class Client {
		private String accountServiceUrl;
		private int timeout = 5000;
	}
}
