package baas.infra.core;

public interface CacheManagerAdapter {
    <T> void put(String key, T value, long timeoutSeconds);

    <T> T get(String key, Class<T> clazz);

    void delete(String key);
}