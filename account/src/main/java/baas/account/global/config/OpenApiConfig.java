package baas.account.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

	@Bean
	public OpenAPI openAPI() {
		Info info = new Info()
			.title("BaaS API")
			.version("v1.0.0")
			.description("Banking as a Service API 문서");

		return new OpenAPI()
			.components(new Components())
			.info(info);
	}
}
