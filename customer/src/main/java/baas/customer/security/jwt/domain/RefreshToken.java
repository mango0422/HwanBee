package baas.customer.security.jwt.domain;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;


@AllArgsConstructor
@Getter
@Builder
@RedisHash(value = "refreshToken", timeToLive = 60 * 60 * 24 * 30)
public class RefreshToken {

    @Id
    private String refreshToken;


    private String userId;


    public void update(String refreshToken) {
        this.refreshToken = refreshToken;

    }
}
