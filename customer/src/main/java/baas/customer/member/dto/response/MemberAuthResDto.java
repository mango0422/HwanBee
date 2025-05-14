package baas.customer.member.dto.response;

public record MemberAuthResDto(
        Long id,
        String name,
        String email
) {
    public static MemberAuthResDto of(
            Long id,
            String name,
            String email

    ) {
        return new MemberAuthResDto(id, name, email);
    }
}
