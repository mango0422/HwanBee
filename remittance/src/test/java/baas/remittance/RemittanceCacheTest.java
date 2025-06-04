package baas.remittance;

import baas.remittance.service.cache.RemittanceCache;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * ▶ RemittanceCache 테스트
 */
@DisplayName("▶ RemittanceCache 테스트")
class RemittanceCacheTest {
    @Mock private baas.infra.core.CacheManagerAdapter cacheAdapter;
    @Mock private io.micrometer.core.instrument.MeterRegistry meterRegistry;

    @InjectMocks private RemittanceCache remittanceCache;

    @BeforeEach
    void initMocks() {
        MockitoAnnotations.openMocks(this);
        // meterRegistry.counter(...)에 대해 아무 동작 없이 넘어가도록 설정
        when(meterRegistry.counter(anyString(), any(String[].class)))
                .thenReturn(io.micrometer.core.instrument.Counter.builder("dummy").register(meterRegistry));
    }

    @Test
    @DisplayName("saveTx → cache.put 정상 호출")
    void testSaveTx_Normal() {
        doNothing().when(cacheAdapter).put(eq("orchestration:testId"), eq(Boolean.TRUE), eq(600L));
        remittanceCache.saveTx("testId", 600L);
        verify(cacheAdapter, times(1)).put("orchestration:testId", Boolean.TRUE, 600L);
    }

    @Test
    @DisplayName("existsTx → 키 있으면 true 반환")
    void testExistsTx_Present() {
        when(cacheAdapter.get("orchestration:testId", Boolean.class)).thenReturn(Boolean.TRUE);
        boolean exists = remittanceCache.existsTx("testId");
        assertTrue(exists);
        verify(cacheAdapter, times(1)).get("orchestration:testId", Boolean.class);
    }

    @Test
    @DisplayName("existsTx → RedisConnectionFailureException 발생 시 false 반환")
    void testExistsTx_RedisDown() {
        when(cacheAdapter.get("orchestration:testId", Boolean.class))
                .thenThrow(new org.springframework.data.redis.RedisConnectionFailureException("fail"));
        boolean exists = remittanceCache.existsTx("testId");
        assertFalse(exists);
        verify(cacheAdapter, times(1)).get("orchestration:testId", Boolean.class);
    }

    @Test
    @DisplayName("delete → cache.delete 정상 호출")
    void testDelete_Normal() {
        doNothing().when(cacheAdapter).delete("orchestration:testId");
        remittanceCache.delete("testId");
        verify(cacheAdapter, times(1)).delete("orchestration:testId");
    }
}
