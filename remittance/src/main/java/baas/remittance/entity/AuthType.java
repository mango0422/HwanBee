package baas.remittance.entity;

import lombok.Getter;

@Getter
public enum AuthType {
    PIN("핀 번호 인증"),
    ACCOUNT_PWD("계좌 비밀번호");

    private final String description;

    AuthType(String description) {
        this.description = description;
    }
}
