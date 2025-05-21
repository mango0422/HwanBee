package baas.remittance.config;

import baas.remittance.error.*;
import io.grpc.*;
import org.springframework.stereotype.Component;

import javax.security.auth.login.AccountNotFoundException;

/**
 * ServiceImpl 내부에서 RuntimeException 이 throw 되면
 * gRPC Status 로 변환해 클라이언트에게 전달.
 */
@Component
public class GrpcExceptionInterceptor implements ServerInterceptor {

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
            ServerCall<ReqT, RespT> call,
            Metadata headers,
            ServerCallHandler<ReqT, RespT> next) {

        return new ForwardingServerCallListener.SimpleForwardingServerCallListener<>(
                next.startCall(call, headers)) {

            @Override
            public void onHalfClose() {
                try {
                    super.onHalfClose();
                } catch (RemittanceException.DuplicateTransactionException e) {
                    close(Status.ALREADY_EXISTS, e);
                } catch (RemittanceException.InsufficientBalanceException e) {
                    close(Status.FAILED_PRECONDITION, e);
                } catch (RemittanceException e) {
                    close(Status.INTERNAL.withDescription(e.getMessage()), e);
                } catch (Exception e) {
                    close(Status.INTERNAL.withDescription("UNKNOWN_SERVER_ERROR"), e);
                }
            }

            private void close(Status status, Exception ex) {
                call.close(status.withCause(ex), new Metadata());
            }
        };
    }
}
