//package baas.gateway.logging;
//
//import io.lettuce.core.cluster.event.ClusterTopologyChangedEvent;
//import io.lettuce.core.cluster.event.TopologyRefreshEvent;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.context.event.EventListener;
//import org.springframework.stereotype.Component;
//
//@Component
//public class ClusterRefreshLogger {
//
//    private static final Logger log = LoggerFactory.getLogger(ClusterRefreshLogger.class);
//
//    @EventListener
//    public void onTopologyChanged(ClusterTopologyChangedEvent event) {
//        log.debug(">>> Cluster topology changed!");
//        log.debug("    Before: {}", event.before());
//        log.debug("    After:  {}", event.after());
//    }
//
//    // Adaptive 갱신(예: MOVED 발생)
//    @EventListener
//    public void onRefreshInitiated(TopologyRefreshEvent event) {
//        log.debug(">>> Topology refresh initiated. Sources: {}", event.getTopologyRefreshSource());
//    }
//}