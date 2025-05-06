package baas.customer.member.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum LegalType {
    INDIVIDUAL("INDIVIDUAL"),
    BUSINESS("BUSINESS"),
    GOVERNMENT("GOVERNMENT");

    private final String type;
}
