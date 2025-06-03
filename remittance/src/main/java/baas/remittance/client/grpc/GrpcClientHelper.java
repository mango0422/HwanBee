package baas.remittance.client.grpc;

import com.google.common.util.concurrent.*;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Supplier;

@Slf4j
public class GrpcClientHelper {

    /** 공통 금액 변환: 원(BigDecimal) → minor-unit long */
    public static long toMinorUnit(BigDecimal amount) {
        return amount.multiply(BigDecimal.valueOf(100)).longValue();
    }

    /** ★ 모든 Unary RPC 공통 호출 */
    public static <Resp> Mono<Resp> unary(
            Supplier<ListenableFuture<Resp>> supplier,
            Function<Resp, Boolean> success,
            Function<Throwable, Throwable> errMapper,
            Duration timeout,
            int maxRetries) {

        return Mono.fromFuture(toCompletableFuture(supplier.get()))
                .timeout(timeout)
                .flatMap(r -> success.apply(r)
                        ? Mono.just(r)
                        : Mono.error(new IllegalStateException("gRPC 응답 실패")))
                .retryWhen(Retry.backoff(maxRetries, Duration.ofMillis(200)))
                .onErrorMap(errMapper);
    }

    public static <Resp> Resp unarySync(
            Supplier<ListenableFuture<Resp>> supplier,
            Function<Resp, Boolean> success,
            Function<Throwable, Throwable> errMapper,
            Duration timeout,
            int maxRetries) {

        return unary(supplier, success, errMapper, timeout, maxRetries)
                .block();   // <─ 호출부에서 block 대신 Helper에서 처리
    }

    public static <T> CompletableFuture<T> toCompletableFuture(ListenableFuture<T> future) {
        CompletableFuture<T> completable = new CompletableFuture<>();
        Futures.addCallback(future, new FutureCallback<>() {
            @Override
            public void onSuccess(T result) {
                completable.complete(result);
            }

            @Override
            public void onFailure(Throwable t) {
                completable.completeExceptionally(t);
            }
        }, MoreExecutors.directExecutor());
        return completable;
    }
}
