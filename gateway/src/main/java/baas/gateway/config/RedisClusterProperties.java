//package baas.gateway.config;
//
//import org.springframework.boot.context.properties.ConfigurationProperties;
//import org.springframework.stereotype.Component;
//
//import java.util.List;
//
//@Component
//@ConfigurationProperties(prefix = "spring.data.redis.cluster")
//public class RedisClusterProperties {
//
//    /**
//     * spring.data.redis.cluster.nodes
//     */
//    private List<String> nodes;
//
//    /**
//     * spring.data.redis.cluster.max-redirects
//     */
//    private Integer maxRedirects;
//
//    // getters / setters
//
//    public List<String> getNodes() {
//        return nodes;
//    }
//
//    public void setNodes(List<String> nodes) {
//        this.nodes = nodes;
//    }
//
//    public Integer getMaxRedirects() {
//        return maxRedirects;
//    }
//
//    public void setMaxRedirects(Integer maxRedirects) {
//        this.maxRedirects = maxRedirects;
//    }
//}
