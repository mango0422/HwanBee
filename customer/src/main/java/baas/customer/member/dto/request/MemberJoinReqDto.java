package baas.customer.member.dto.request;

import baas.customer.member.domain.LegalType;
import jakarta.validation.constraints.*;


public record MemberJoinReqDto(
        @NotBlank(message = "이름은 필수 입력값입니다.")
        @Size(max = 45, message = "이름은 최대 45자까지 가능합니다.")
        String name,

        @NotBlank(message = "이메일은 필수 입력값입니다.")
        @Email(message = "유효한 이메일 형식이어야 합니다.")
        @Size(max = 45, message = "이메일은 최대 45자까지 가능합니다.")
        String email,

        @NotBlank(message = "전화번호는 필수 입력값입니다.")
        @Pattern(
                regexp = "^\\+?[0-9]{1,3}?[- .]?[0-9]{1,14}$",
                message = "유효한 전화번호 형식이어야 합니다."
        )
        String phoneNumber,

        @NotBlank(message = "주소는 필수 입력값입니다.")
        @Size(max = 100, message = "주소는 최대 100자까지 가능합니다.")
        String address,

        @NotBlank(message = "비밀번호는 필수 입력값입니다.")
        @Pattern(regexp = "\\d{6}", message = "비밀번호는 숫자 6자리여야 합니다.")
        @Size(min = 6, max = 6, message = "비밀번호는 정확히 6자리여야 합니다.")
        String password,

        @NotNull(message = "법인 구분은 필수 입력값입니다.")
        LegalType legalType
) {

}
