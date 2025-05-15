//package baas.gateway.config;
//
//import io.lettuce.core.RedisURI;
//import io.lettuce.core.cluster.ClusterClientOptions;
//import io.lettuce.core.cluster.ClusterTopologyRefreshOptions;
//import io.lettuce.core.cluster.RedisClusterClient;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.context.annotation.Primary;            // ← 추가
//import org.springframework.data.redis.connection.RedisPassword;
//import org.springframework.data.redis.connection.RedisClusterConfiguration;
//import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
//import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
//import org.springframework.util.StringUtils;
//
//import java.time.Duration;
//import java.util.List;
//
//@Configuration
//public class RedisClusterClientConfig {
//
//    private final RedisClusterProperties clusterProps;
//
//    @Value("${spring.data.redis.username:}")
//    private String username;
//
//    @Value("${spring.data.redis.password:}")
//    private String password;
//
//    public RedisClusterClientConfig(RedisClusterProperties clusterProps) {
//        this.clusterProps = clusterProps;
//    }
//
//    // --- 1) RequestRateLimiter 등에서 쓸 ReactiveRedisConnectionFactory
//    @Bean
//    @Primary  // ← 여기에 붙여서 이 빈을 기본으로 선택하게 만듭니다
//    public ReactiveRedisConnectionFactory reactiveRedisConnectionFactory() {
//        RedisClusterConfiguration config = new RedisClusterConfiguration(clusterProps.getNodes());
//        config.setMaxRedirects(clusterProps.getMaxRedirects());
//        if (StringUtils.hasText(username)) {
//            config.setUsername(username);
//        }
//        if (StringUtils.hasText(password)) {
//            config.setPassword(RedisPassword.of(password));
//        }
//        LettuceConnectionFactory factory = new LettuceConnectionFactory(config);
//        factory.afterPropertiesSet();
//        return factory;
//    }
//
//    // --- 2) 토폴로지 로깅용 RedisClusterClient
//    @Bean(destroyMethod = "shutdown")
//    public RedisClusterClient redisClusterClient() {
//        List<RedisURI> uris = clusterProps.getNodes().stream()
//                .map(addr -> {
//                    String[] p = addr.split(":");
//                    RedisURI.Builder b = RedisURI.Builder.redis(p[0], Integer.parseInt(p[1]));
//                    if (StringUtils.hasText(password)) {
//                        b.withPassword(password.toCharArray());
//                    }
//                    return b.build();
//                })
//                .toList();
//
//        RedisClusterClient client = RedisClusterClient.create(uris);
//        ClusterTopologyRefreshOptions refreshOptions = ClusterTopologyRefreshOptions.builder()
//                .enableAllAdaptiveRefreshTriggers()
//                .enablePeriodicRefresh(Duration.ofSeconds(60))
//                .build();
//        ClusterClientOptions clientOptions = ClusterClientOptions.builder()
//                .topologyRefreshOptions(refreshOptions)
//                .build();
//        client.setOptions(clientOptions);
//        return client;
//    }
//}
