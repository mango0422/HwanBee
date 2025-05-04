package baas.exchange.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ForeignDeposit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String accountNumber;

    /**
     * ManyToOne을 사용한 이유
     *
     * 사용자 A는 USD 외화 계좌 하나
     * 사용자 B도 USD 외화 계좌 하나
     */
    @ManyToOne
    @JoinColumn(name = "currency_id")
    private Currency currency;

    private BigDecimal balance;

    private Long memberId;

    private LocalDateTime lastUpdatedAt;
}