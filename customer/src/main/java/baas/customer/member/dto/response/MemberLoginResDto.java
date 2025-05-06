package baas.customer.member.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MemberLoginResDto {

    private String accessToken;
    private String refreshToken;

}
