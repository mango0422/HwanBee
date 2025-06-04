package baas.remittance;

import baas.remittance.client.grpc.GrpcClientHelper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ▶ GrpcClientHelper 금액 변환 로직 테스트 (toMinorUnit)
 */
@DisplayName("▶ GrpcClientHelper 금액 변환 테스트")
class GrpcClientMapperTest {

    @Test
    @DisplayName("toMinorUnit(BigDecimal) → long")
    void testToMinorUnit() {
        BigDecimal amount = new BigDecimal("1234.56");
        long result = GrpcClientHelper.toMinorUnit(amount);
        assertEquals(123456L, result);

        amount = new BigDecimal("100");
        assertEquals(10000L, GrpcClientHelper.toMinorUnit(amount));

        amount = new BigDecimal("0.01");
        assertEquals(1L, GrpcClientHelper.toMinorUnit(amount));
    }
}