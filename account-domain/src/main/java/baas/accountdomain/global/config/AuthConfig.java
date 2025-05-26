package baas.accountdomain.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AuthConfig {
	@Bean // 컴포넌트는 안되냐
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
