package baas.customer.member.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MemberLoginRes {
    private boolean success;
    private String message;
    private String accessToken;
    private String refreshToken;

}