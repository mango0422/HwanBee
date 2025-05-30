package baas.exchange.v2.domain;

import baas.common.domain.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name= "exchange_state_log")
@NoArgsConstructor(access= AccessLevel.PROTECTED)
@Getter
public class ExchangeStateLog extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sagaId;
    private EventType state;
    private String detail;

    @Builder
    public ExchangeStateLog(String sagaId, EventType state, String detail) {
        this.sagaId = sagaId;
        this.state = state;
        this.detail = detail;
    }


}
