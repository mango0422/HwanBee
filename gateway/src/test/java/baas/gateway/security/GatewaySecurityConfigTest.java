package baas.gateway.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GatewaySecurityConfigTest {

    @Autowired
    private WebTestClient webClient;

    @Test
    void whenNoAuth_thenUnauthorized() {
        webClient.get()
                .uri("/api/customers/v1/me")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void swaggerUiIsPublic() {
        webClient.get()
                .uri("/swagger-ui/index.html")
                .exchange()
                .expectStatus().is2xxSuccessful();
    }

    @Test
    void loginIsPublic() {
        webClient.post()
                .uri("/api/customers/v1/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"email\":\"hong.gildong@example.com\",\"password\":\"123456\"}")
                .exchange()
                .expectStatus().is2xxSuccessful();
    }

    @Test
    void whenValidToken_thenOk() {

        String token = "eyJraWQiOiJyc2Eta2V5LTEiLCJ0eXAiOiJKV1QiLCJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJBY2Nlc3NUb2tlbiIsImV4cCI6MTc0NzA5NjU3NCwidXNlcklkIjoxLCJlbWFpbCI6ImhvbmcuZ2lsZG9uZ0BleGFtcGxlLmNvbSJ9.gyiw-MSjXap3etEUvRSfgr05ja-jxVgqJ2LUVS3KY5bUF1rV0qMvjl3NL-Ng7-bEJrAK9eokyEooXKBydD6cZ14lGTqeJq4QD4JkVR6GIK18WDAEDrGmGnNH0XHv67prs9DfRviKZq3Xdsh6zaNf-3mjGGfffCYoXFkcypF9F1O1aocFSkFrMd4I5JMQh21m0ZUxUPjaWaJnTfFl3dgYaBa5oEX2Y51EPWVJ2blKqz-xQoG-uB70m7B3bEK9n7Uz1f7F4lHHOXfOPMwjW1qZ7sTvA8Kcj3_ig78iiNNFauFHSYe5pyPUNt-mAiX1fnb6jFneDVL8gpIJ3BVDghVcRA";
        webClient.get()
                .uri("/api/customers/v1/me")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange()
                .expectStatus().is2xxSuccessful();
    }
}