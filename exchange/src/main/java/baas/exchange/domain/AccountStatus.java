package baas.exchange.domain;


import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AccountStatus {
    OPEN("개설"),
    FROZEN("동결"),
    CLOSE("해지");
    private final String value;
}
