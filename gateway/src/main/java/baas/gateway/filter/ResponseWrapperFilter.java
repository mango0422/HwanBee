package baas.gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
public class ResponseWrapperFilter implements WebFilter {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        var originalResponse = exchange.getResponse();
        var bufferFactory = originalResponse.bufferFactory();

        return chain.filter(exchange).then(Mono.defer(() -> {
            var status = originalResponse.getStatusCode();
            if (status != null && status.is2xxSuccessful()) {
                SuccessResponse wrapper = new SuccessResponse("요청에 성공하였습니다.", null);
                byte[] bytes;
                try{
                    bytes = mapper.writeValueAsBytes(wrapper);
                } catch (JsonProcessingException e){
                    bytes = ("{\"message\":\"Serialization error\",\"data\":null}").getBytes();
                }
                originalResponse.getHeaders().setContentType(MediaType.APPLICATION_JSON);
                DataBuffer buffer = bufferFactory.wrap(bytes);
                return originalResponse.writeWith(Mono.just(buffer));
            }
            return Mono.empty();
        }));
    }
}
