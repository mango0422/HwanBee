package baas.customer.member.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MemberLoginResDto {
    private boolean success;
    private String message;
    private String accessToken;
    private String refreshToken;

}