package baas.customer.member.dto.response;

import baas.customer.member.domain.KycStatus;
import baas.customer.member.domain.LegalType;
import baas.customer.member.domain.Member;

public record MemberInfoResDto(
        Long id,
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
                member.getId(),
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
