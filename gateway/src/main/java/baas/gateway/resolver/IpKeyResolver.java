//package baas.gateway.resolver;
//
//import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
//import org.springframework.stereotype.Component;
//import org.springframework.web.server.ServerWebExchange;
//import reactor.core.publisher.Mono;
//
//import java.util.Optional;
//
//@Component("ipKeyResolver")
//public class IpKeyResolver implements KeyResolver {
//    @Override
//    public Mono<String> resolve(ServerWebExchange exchange) {
//        return Mono.justOrEmpty(exchange.getRequest()
//                        .getHeaders()
//                        .getFirst("X-Forwarded-For"))
//                .switchIfEmpty(Mono.justOrEmpty(
//                        Optional.ofNullable(exchange.getRequest().getRemoteAddress())
//                                .map(addr -> addr.getAddress().getHostAddress())
//                ));
//    }
//}
