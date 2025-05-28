package baas.exchange.v2.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Currency {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "currency_id")
    private Long id;
    private String name;         // 예: "United States Dollar"
    private String symbol;       // 예: "$"
    private int decimalPlaces;   // 예: USD는 2, JPY는 0, BTC는 8
}
