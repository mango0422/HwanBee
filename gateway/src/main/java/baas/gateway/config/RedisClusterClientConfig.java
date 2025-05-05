package baas.gateway.config;

import io.lettuce.core.RedisURI;
import io.lettuce.core.cluster.ClusterClientOptions;
import io.lettuce.core.cluster.ClusterTopologyRefreshOptions;
import io.lettuce.core.cluster.RedisClusterClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.List;

@Configuration
public class RedisClusterClientConfig {

    private final RedisClusterProperties props;

    public RedisClusterClientConfig(RedisClusterProperties props) {
        this.props = props;
    }

    @Bean(destroyMethod = "shutdown")
    public RedisClusterClient redisClusterClient() {
        List<RedisURI> uris = props.getClusterNodes().stream()
                .map(addr -> {
                    var parts = addr.split(":");
                    // 1) char[] 방식
                    char[] pwdChars = props.getPassword().toCharArray();
                    RedisURI.Builder builder = RedisURI.Builder.redis(parts[0], Integer.parseInt(parts[1]))
                            .withPassword(pwdChars);
                    // 2) ACL 사용자 인증 시
                    return builder.build();
                })
                .toList();

        RedisClusterClient client = RedisClusterClient.create(uris);
        ClusterTopologyRefreshOptions refreshOptions = ClusterTopologyRefreshOptions.builder()
                .enableAllAdaptiveRefreshTriggers()
                .enablePeriodicRefresh(Duration.ofSeconds(60))
                .build();
        ClusterClientOptions clientOptions = ClusterClientOptions.builder()
                .topologyRefreshOptions(refreshOptions)
                .build();
        client.setOptions(clientOptions);
        return client;
    }
}
