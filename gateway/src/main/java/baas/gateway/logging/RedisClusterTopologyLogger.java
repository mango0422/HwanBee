//package baas.gateway.logging;
//
//import io.lettuce.core.cluster.RedisClusterClient;
//import io.lettuce.core.cluster.api.StatefulRedisClusterConnection;
//import io.lettuce.core.cluster.models.partitions.RedisClusterNode;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.boot.context.event.ApplicationReadyEvent;
//import org.springframework.context.event.EventListener;
//import org.springframework.stereotype.Component;
//
//import java.util.Collection;
//
//@Component
//public class RedisClusterTopologyLogger {
//
//    private static final Logger log = LoggerFactory.getLogger(RedisClusterTopologyLogger.class);
//    private final RedisClusterClient clusterClient;
//
//    public RedisClusterTopologyLogger(RedisClusterClient clusterClient) {
//        this.clusterClient = clusterClient;
//    }
//
//    @EventListener(ApplicationReadyEvent.class)
//    public void logClusterTopology() {
//        try (StatefulRedisClusterConnection<String, String> connection = clusterClient.connect()) {
//            Collection<RedisClusterNode> nodes = connection.getPartitions().getPartitions();
//            log.info("=== Redis Cluster Topology ===");
//            nodes.forEach(node -> {
//                String role = node.is(RedisClusterNode.NodeFlag.MASTER) ? "MASTER"
//                        : node.is(RedisClusterNode.NodeFlag.SLAVE)  ? "SLAVE"
//                        : "UNKNOWN";
//                log.info("NodeId: {}, Address: {}:{}, Role: {}, Flags: {}",
//                        node.getNodeId(),
//                        node.getUri().getHost(), node.getUri().getPort(),
//                        role,
//                        node.getFlags());
//            });
//        } catch (Exception e) {
//            log.error("Failed to fetch Redis cluster topology", e);
//        }
//    }
//}