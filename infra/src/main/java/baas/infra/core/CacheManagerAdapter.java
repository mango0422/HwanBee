package baas.infra.core;

/**
 * 캐시 관리 기능을 정의하는 어댑터 인터페이스.
 * 다양한 캐시 구현체(예: Redis, Ehcache)에 대한 추상화를 제공하여,
 * 실제 캐시 기술이 변경되어도 클라이언트 코드는 영향을 받지 않도록 합니다.
 */
public interface CacheManagerAdapter {
    /**
     * 지정된 키와 값으로 데이터를 캐시에 저장합니다.
     *
     * @param key 캐시에 저장할 데이터의 키
     * @param value 캐시에 저장할 데이터 객체
     * @param timeoutSeconds 데이터가 캐시에서 유지될 시간 (초 단위). 0 이하의 값이면 기본 타임아웃이 적용됩니다.
     * @param <T> 값의 타입
     */
    <T> void put(String key, T value, long timeoutSeconds);

    /**
     * 지정된 키에 해당하는 데이터를 캐시에서 가져옵니다.
     *
     * @param key 캐시에서 가져올 데이터의 키
     * @param clazz 반환될 데이터의 클래스 타입
     * @param <T> 값의 타입
     * @return 캐시에서 가져온 데이터 객체. 해당 키가 없거나 만료된 경우 null을 반환할 수 있습니다.
     */
    <T> T get(String key, Class<T> clazz);

    /**
     * 지정된 키에 해당하는 데이터를 캐시에서 삭제합니다.
     *
     * @param key 캐시에서 삭제할 데이터의 키
     */
    void delete(String key);
}