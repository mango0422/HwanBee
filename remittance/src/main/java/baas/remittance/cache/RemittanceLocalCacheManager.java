package baas.remittance.cache;

import baas.infra.core.CacheManagerAdapter;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RemittanceLocalCacheManager implements CacheManagerAdapter {

    private final Map<String, Object> store = new ConcurrentHashMap<>();

    @Override
    public <T> void put(String key, T value, long timeoutSeconds) {
        // timeout 무시하거나 필요시 ScheduledExecutorService로 TTL 구현 가능
        store.put(key, value);
    }

    @Override
    public <T> T get(String key, Class<T> clazz) {
        Object value = store.get(key);
        if (value == null) return null;
        return clazz.cast(value);
    }

    @Override
    public void delete(String key) {
        store.remove(key);
    }
}
