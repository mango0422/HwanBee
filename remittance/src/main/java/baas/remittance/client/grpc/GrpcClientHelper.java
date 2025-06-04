package baas.remittance.client.grpc;

import com.google.common.util.concurrent.*;
import io.grpc.StatusRuntimeException;
import java.util.concurrent.TimeoutException;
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
            Function<Resp, Boolean> successFn,
            Function<Throwable, Throwable> errMapper,
            Duration timeout,
            int maxRetries,
            String grpcMethodName  // 예: "withdraw", "deposit"
    ) {
        return Mono.defer(() -> {
                    // 1) Supplier에서 ListenableFuture<T> 얻어서 CompletableFuture로 변환
                    log.debug("[gRPC → {}] 호출 시작", grpcMethodName);
                    Mono<Resp> fromFutureMono = Mono.fromFuture(() -> toCompletableFuture(supplier.get()));

                    // 2) 응답이 오면 successFn 검사 → false 면 ISE 던지기
                    return fromFutureMono.flatMap(resp -> {
                        log.debug("[gRPC ← {}] 응답 도착, success={}", grpcMethodName, successFn.apply(resp));
                        if (successFn.apply(resp)) {
                            return Mono.just(resp);
                        } else {
                            log.warn("[gRPC ← {}] 응답은 왔지만 success=false", grpcMethodName);
                            return Mono.error(new IllegalStateException("gRPC 응답 실패"));
                        }
                    });
                })
                // 3) timeout 적용
                .timeout(timeout)
                // 4) maxRetries만큼 재시도
                .retryWhen(
                        Retry.backoff(maxRetries, Duration.ofMillis(200))
                        .maxBackoff(Duration.ofSeconds(2))
                        .filter(ex -> ex instanceof StatusRuntimeException || ex instanceof TimeoutException)
                )
                // 5) 재시도까지 모두 소진한 뒤(onError 시)에만 errMapper 적용
                .onErrorMap(original -> {
                    log.error("[gRPC] {} 에서 에러 발생: {}", grpcMethodName, original.toString());
                    // (a) success=false로 던진 ISE인 경우: 그대로 던진다
                    if (original instanceof IllegalStateException
                            && original.getMessage().equals("gRPC 응답 실패")) {
                        return original;
                    }
                    // (b) 그 외(통신 예외, TimeoutException 등)일 경우: errMapper를 거쳐서 던진다
                    log.error("[gRPC] {} 에서 최종 에러: {}", grpcMethodName, original.toString());
                    return errMapper.apply(original);
                });
    }

    public static <Resp> Resp unarySync(
            Supplier<ListenableFuture<Resp>> supplier,
            Function<Resp, Boolean> success,
            Function<Throwable, Throwable> errMapper,
            Duration timeout,
            int maxRetries,
            String grpcMethodName // 예: "withdraw", "deposit"
    )  {

        return unary(supplier, success, errMapper, timeout, maxRetries, grpcMethodName)
                .block();   // <─ 호출부에서 block 대신 Helper에서 처리
    }

    /**
     * ListenableFuture<T>를 CompletableFuture<T>로 변환하는 헬퍼.
     * Guava ListenableFuture<T>에 리스너를 달아서, 완료되면 CompletableFuture에 완전하게 옮겨 준다.
     */
    private static <T> CompletableFuture<T> toCompletableFuture(ListenableFuture<T> lf) {
        CompletableFuture<T> cf = new CompletableFuture<>();
        lf.addListener(() -> {
            try {
                // Guava Future 완료 시점에 get()을 호출해서 결과를 꺼낸다
                cf.complete(lf.get());
            } catch (Throwable ex) {
                cf.completeExceptionally(ex);
            }
        }, Runnable::run);
        return cf;
    }
}
