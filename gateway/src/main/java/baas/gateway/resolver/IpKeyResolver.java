package baas.gateway.resolver;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component("ipKeyResolver")
public class IpKeyResolver implements KeyResolver {
    private static final Logger log = LoggerFactory.getLogger(IpKeyResolver.class);

    @Override
    public Mono<String> resolve(ServerWebExchange exchange) {
        return Mono.just(exchange.getRequest()
                .getHeaders()
                .getFirst("X-Forwarded-For"));
    }
}
