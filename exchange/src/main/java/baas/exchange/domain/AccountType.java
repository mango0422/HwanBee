package baas.exchange.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AccountType {
    DEPOSIT("예치"),
    WALLET("지갑"),
    EXCHANGE("거래소");
    private final String value;
}
