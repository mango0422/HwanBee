package baas.customer.security.jwt.dto;


import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MemberLoginSuccessRes {
    private boolean success;
    private String message;
    private String accessToken;
    private String refreshToken;

}
