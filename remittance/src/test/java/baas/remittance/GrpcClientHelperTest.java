package baas.remittance;

import baas.remittance.client.grpc.GrpcClientHelper;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ▶ GrpcClientHelper: 정상 응답·에러 분기·타임아웃/재시도 로직 검증
 */
@DisplayName("▶ GrpcClientHelper 테스트")
public class GrpcClientHelperTest {

    /**
     * 1) unarySync: ListenableFuture이 성공 리턴(success=true)할 때, 해당 객체를 그대로 반환하는지 확인
     */
    @Test
    @DisplayName("unarySync 정상 응답 (success=true) 반환")
    void testUnarySync_Success() {
        // 1. Response 타입으로 임의의 객체 정의
        class DummyResponse {
            private final boolean success;
            public DummyResponse(boolean success) { this.success = success; }
            public boolean getSuccess() { return success; }
        }

        DummyResponse response = new DummyResponse(true);

        // 2. Supplier가 immediateFuture로 DummyResponse를 반환하도록
        Supplier<ListenableFuture<DummyResponse>> supplier =
                () -> Futures.immediateFuture(response);

        // 3. success 함수: getSuccess()가 true면 정상, 아니면 에러
        Function<DummyResponse, Boolean> successFn = DummyResponse::getSuccess;

        // 4. errMapper: 예외 발생 시 그대로 리턴 (이 테스트에서는 사용되지 않음)
        Function<Throwable, Throwable> errMapper = t -> t;

        // 5. timeout 1초, maxRetries 0 (재시도 없이 바로 block)
        DummyResponse actual = GrpcClientHelper.unarySync(
                supplier, successFn, errMapper, Duration.ofSeconds(1), 0, "test"
        );

        assertSame(response, actual, "success=true인 경우, 동일 객체가 반환되어야 한다.");
    }

    /**
     * 2) unarySync: ListenableFuture이 성공 리턴(success=false)할 때, IllegalStateException을 던지는지 확인
     */
    @Test
    @DisplayName("unarySync 성공 응답(success=false) 시 IllegalStateException 발생")
    void testUnarySync_FalseResult() {
        class DummyResponse {
            private final boolean success;
            public DummyResponse(boolean success) { this.success = success; }
            public boolean getSuccess() { return success; }
        }

        DummyResponse response = new DummyResponse(false);

        Supplier<ListenableFuture<DummyResponse>> supplier =
                () -> Futures.immediateFuture(response);

        Function<DummyResponse, Boolean> successFn = DummyResponse::getSuccess;
        Function<Throwable, Throwable> errMapper = t -> t;

        // success=false → Mono.error(new IllegalStateException("gRPC 응답 실패")) → block() 시 IllegalStateException
        assertThrows(IllegalStateException.class, () ->
                        GrpcClientHelper.unarySync(
                                supplier, successFn, errMapper, Duration.ofSeconds(1), 0, "test"
                        ),
                "success=false인 경우 IllegalStateException이 발생해야 한다."
        );
    }

    /**
     * 3) unarySync: ListenableFuture이 예외를 던질 때(errMapper가 매핑된 예외를 던지는지 확인)
     */
    @Test
    @DisplayName("unarySync 공급 Future가 예외 시 errMapper 호출 및 예외 전달")
    void testUnarySync_FutureException() {
        class DummyResponse {
            public boolean getSuccess() { return true; }
        }

        // 1. Supplier가 immediateFailedFuture로 예외 던지도록
        NullPointerException npe = new NullPointerException("mock NPE");
        Supplier<ListenableFuture<DummyResponse>> supplier =
                () -> Futures.immediateFailedFuture(npe);

        Function<DummyResponse, Boolean> successFn = DummyResponse::getSuccess;

        // 2. errMapper: 들어온 Throwable이 NPE라면, 새로운 IllegalArgumentException("mapped")로 변환
        Function<Throwable, Throwable> errMapper = t -> {
            assertSame(npe, t.getCause(), "원본 예외가 errMapper에 전달되어야 한다.");
            return new IllegalArgumentException("mapped");
        };

        // block() 시, Mono에러가 errMapper를 거쳐 IllegalArgumentException으로 바뀌어 던져짐
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () ->
                GrpcClientHelper.unarySync(
                        supplier, successFn, errMapper, Duration.ofSeconds(1), 0, "test"
                )
        );
        assertEquals("mapped", thrown.getMessage());
    }

    /**
     * 4) unarySync: timeout 동작 확인 (공급 Future가 완료되지 않으므로 TimeoutException 발생)
     */
    @Test
    @DisplayName("unarySync 공급 Future 미완료 시 TimeoutException 발생")
    void testUnarySync_Timeout() {
        class DummyResponse {
            public boolean getSuccess() { return true; }
        }

        // 1. SettableFuture를 생성하되, 완료시키지 않음 (타임아웃 유발)
        com.google.common.util.concurrent.SettableFuture<DummyResponse> hangingFuture =
                com.google.common.util.concurrent.SettableFuture.create();

        Supplier<ListenableFuture<DummyResponse>> supplier = () -> hangingFuture;

        Function<DummyResponse, Boolean> successFn = DummyResponse::getSuccess;
        Function<Throwable, Throwable> errMapper = t -> t;

        // timeout=100ms, maxRetries=0
        // block() 내부에서 Mono.timeout(100ms) → reactor.core.Exceptions$TimeoutException
        assertThrows(Exception.class, () ->
                        GrpcClientHelper.unarySync(
                                supplier, successFn, errMapper, Duration.ofMillis(100), 0, "test"
                        ),
                "미완료 Future 시 TimeoutException 혹은 그 래퍼 예외가 발생해야 한다."
        );
    }

    /**
     * 5) unary: Reactor Mono 버전 테스트 - 성공 흐름 (success=true) 및 에러 분기 확인
     */
    @Test
    @DisplayName("unary(Mono) 정상 응답 및 success=false 시 error 흐름")
    void testUnary_MonoFlow() {
        class DummyResponse {
            private final boolean success;
            DummyResponse(boolean success) { this.success = success; }
            public boolean getSuccess() { return success; }
        }

        // (a) 성공 케이스: immediateFuture(success=true)
        Supplier<ListenableFuture<DummyResponse>> okSupplier =
                () -> Futures.immediateFuture(new DummyResponse(true));

        Function<DummyResponse, Boolean> successFn = DummyResponse::getSuccess;

        Function<Throwable, Throwable> errMapper = t -> new RuntimeException("mapped:" + t.getMessage());

        Mono<DummyResponse> okMono = GrpcClientHelper.unary(
                okSupplier, successFn, errMapper, Duration.ofSeconds(1), 0, "test"
        );

        StepVerifier.create(okMono)
                .expectNextMatches(DummyResponse::getSuccess)
                .verifyComplete();

        // (b) success=false 케이스: immediateFuture(success=false) → Mono.error(IllegalStateException)
        Supplier<ListenableFuture<DummyResponse>> falseSupplier =
                () -> Futures.immediateFuture(new DummyResponse(false));
        Mono<DummyResponse> failMono = GrpcClientHelper.unary(
                falseSupplier, successFn, errMapper, Duration.ofSeconds(1), 0, "test"
        );

        StepVerifier.create(failMono)
                .expectErrorMatches(ex ->
                        ex instanceof IllegalStateException &&
                                ex.getMessage().contains("gRPC 응답 실패"))
                .verify();

        // (c) Future 예외 케이스: immediateFailedFuture → errMapper 적용
        NullPointerException npe = new NullPointerException("npe");
        Supplier<ListenableFuture<DummyResponse>> exSupplier =
                () -> Futures.immediateFailedFuture(npe);

        Mono<DummyResponse> errMono = GrpcClientHelper.unary(
                exSupplier, successFn, t -> new IllegalStateException("mappedErr"), Duration.ofSeconds(1), 0, "test"
        );

        StepVerifier.create(errMono)
                .expectErrorMatches(ex -> ex instanceof IllegalStateException &&
                        ex.getMessage().equals("mappedErr"))
                .verify();
    }

    /**
     * 6) unary: 타임아웃 및 재시도 동작 확인
     *    - 첫 번째 시도에서는 delay가 길어 Mono.timeout에 걸리고
     *    - 두 번째 시도에서는 정상 응답 리턴(재시도 1회 설정)
     */
    @Test
    @DisplayName("unary(Mono) 타임아웃 후 재시도 시 정상 응답")
    void testUnary_MonoTimeoutAndRetry() {
        class DummyResponse {
            private final boolean success;
            DummyResponse(boolean success) { this.success = success; }
            public boolean getSuccess() { return success; }
        }

        // 1. 첫 번째 호출 시 걸리도록, 두 번째 호출 시 즉시 성공하도록 순서 조정
        AtomicInteger callCount = new AtomicInteger(0);

        Supplier<ListenableFuture<DummyResponse>> supplier = () -> {
            int idx = callCount.getAndIncrement();
            if (idx == 0) {
                // 첫 번째 호출: 오래 지연되는 Future (SettableFuture를 완료하지 않음)
                return com.google.common.util.concurrent.SettableFuture.create();
            } else {
                // 두 번째 호출: 즉시 성공하는 Future
                return Futures.immediateFuture(new DummyResponse(true));
            }
        };

        Function<DummyResponse, Boolean> successFn = DummyResponse::getSuccess;
        Function<Throwable, Throwable> errMapper = t -> new RuntimeException("mappedRetry:" + t.getMessage());

        // timeout=100ms, maxRetries=1 (즉, 첫 번째 실패 후 두 번째 시도 재시도)
        Mono<DummyResponse> retryMono = GrpcClientHelper.unary(
                supplier, successFn, errMapper, Duration.ofMillis(100), 1, "test"
        );

        StepVerifier.create(retryMono)
                .expectNextMatches(DummyResponse::getSuccess)
                .verifyComplete();

        // 호출 횟수는 총 2번이어야 함
        assertEquals(2, callCount.get());
    }
}
