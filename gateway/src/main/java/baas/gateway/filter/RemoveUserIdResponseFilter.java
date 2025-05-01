package baas.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import reactor.core.publisher.Mono;

@Component
public class RemoveUserIdResponseFilter implements GlobalFilter, Ordered {
    private static final Logger log = LoggerFactory.getLogger(RemoveUserIdResponseFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        log.info(">>> RemoveUserIdResponseFilter START");
        return chain.filter(exchange).then(
                Mono.fromRunnable(() -> {
                    exchange.getResponse().getHeaders().remove("X-USER-ID");
                }));
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE; // 가장 마지막에 실행
    }
}
