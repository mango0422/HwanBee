package baas.customer.member.dto.response;


import baas.member.domain.Member;

public record MemberJoinResDto(
        String name,
        String email
) {


    public static MemberJoinResDto from(Member member) {
        return new MemberJoinResDto(
                member.getName(),
                member.getEmail()
        );
    }
}
