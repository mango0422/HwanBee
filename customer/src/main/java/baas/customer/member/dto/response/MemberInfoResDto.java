package baas.customer.member.dto.response;


import baas.member.domain.KycStatus;
import baas.member.domain.LegalType;
import baas.member.domain.Member;

public record MemberInfoResDto(

        String name,
        String email,
        String phoneNumber,
        String address,
        Long riskScore,
        LegalType legalType,
        KycStatus kycStatus
) {

    public static MemberInfoResDto from(Member member) {
        return new MemberInfoResDto(

                member.getName(),
                member.getEmail(),
                member.getPhoneNumber(),
                member.getAddress(),
                member.getRiskScore(),
                member.getLegalType(),
                member.getKycStatus()
        );
    }
}
