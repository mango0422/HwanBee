package baas.exchange.v2.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.servers.Server;
import jakarta.servlet.ServletContext;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class SwaggerConfig {
    @Bean
    public OpenAPI openAPI(ServletContext servletContext) {
        String contextPath = servletContext.getContextPath();
        Server server = new Server().url(contextPath);
        return new OpenAPI()
                .servers(List.of(server))
                .info(swaggerInfo())
                .addSecurityItem(new SecurityRequirement().addList("access-token"));
    }

    private Info swaggerInfo() {
        License license = new License();
        license.setName("Hwanbee-exchange");

        return new Info()
                .version("v0.0.1")
                .title("\"환비 환전 서버 API문서\"")
                .description("환비 환전 서버의 API 문서 입니다.")
                .license(license);
    }
}
