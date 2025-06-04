package baas.grpc.account.accountownership;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.70.0)",
    comments = "Source: account_ownership.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class AccountOwnershipServiceGrpc {

  private AccountOwnershipServiceGrpc() {}

  public static final java.lang.String SERVICE_NAME = "accountownership.AccountOwnershipService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<baas.grpc.account.accountownership.CheckOwnershipRequest,
      baas.grpc.account.accountownership.CheckOwnershipResponse> getCheckOwnershipMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CheckOwnership",
      requestType = baas.grpc.account.accountownership.CheckOwnershipRequest.class,
      responseType = baas.grpc.account.accountownership.CheckOwnershipResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<baas.grpc.account.accountownership.CheckOwnershipRequest,
      baas.grpc.account.accountownership.CheckOwnershipResponse> getCheckOwnershipMethod() {
    io.grpc.MethodDescriptor<baas.grpc.account.accountownership.CheckOwnershipRequest, baas.grpc.account.accountownership.CheckOwnershipResponse> getCheckOwnershipMethod;
    if ((getCheckOwnershipMethod = AccountOwnershipServiceGrpc.getCheckOwnershipMethod) == null) {
      synchronized (AccountOwnershipServiceGrpc.class) {
        if ((getCheckOwnershipMethod = AccountOwnershipServiceGrpc.getCheckOwnershipMethod) == null) {
          AccountOwnershipServiceGrpc.getCheckOwnershipMethod = getCheckOwnershipMethod =
              io.grpc.MethodDescriptor.<baas.grpc.account.accountownership.CheckOwnershipRequest, baas.grpc.account.accountownership.CheckOwnershipResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "CheckOwnership"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  baas.grpc.account.accountownership.CheckOwnershipRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  baas.grpc.account.accountownership.CheckOwnershipResponse.getDefaultInstance()))
              .setSchemaDescriptor(new AccountOwnershipServiceMethodDescriptorSupplier("CheckOwnership"))
              .build();
        }
      }
    }
    return getCheckOwnershipMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static AccountOwnershipServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<AccountOwnershipServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<AccountOwnershipServiceStub>() {
        @java.lang.Override
        public AccountOwnershipServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new AccountOwnershipServiceStub(channel, callOptions);
        }
      };
    return AccountOwnershipServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports all types of calls on the service
   */
  public static AccountOwnershipServiceBlockingV2Stub newBlockingV2Stub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<AccountOwnershipServiceBlockingV2Stub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<AccountOwnershipServiceBlockingV2Stub>() {
        @java.lang.Override
        public AccountOwnershipServiceBlockingV2Stub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new AccountOwnershipServiceBlockingV2Stub(channel, callOptions);
        }
      };
    return AccountOwnershipServiceBlockingV2Stub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static AccountOwnershipServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<AccountOwnershipServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<AccountOwnershipServiceBlockingStub>() {
        @java.lang.Override
        public AccountOwnershipServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new AccountOwnershipServiceBlockingStub(channel, callOptions);
        }
      };
    return AccountOwnershipServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static AccountOwnershipServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<AccountOwnershipServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<AccountOwnershipServiceFutureStub>() {
        @java.lang.Override
        public AccountOwnershipServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new AccountOwnershipServiceFutureStub(channel, callOptions);
        }
      };
    return AccountOwnershipServiceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void checkOwnership(baas.grpc.account.accountownership.CheckOwnershipRequest request,
        io.grpc.stub.StreamObserver<baas.grpc.account.accountownership.CheckOwnershipResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getCheckOwnershipMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service AccountOwnershipService.
   */
  public static abstract class AccountOwnershipServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return AccountOwnershipServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service AccountOwnershipService.
   */
  public static final class AccountOwnershipServiceStub
      extends io.grpc.stub.AbstractAsyncStub<AccountOwnershipServiceStub> {
    private AccountOwnershipServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected AccountOwnershipServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new AccountOwnershipServiceStub(channel, callOptions);
    }

    /**
     */
    public void checkOwnership(baas.grpc.account.accountownership.CheckOwnershipRequest request,
        io.grpc.stub.StreamObserver<baas.grpc.account.accountownership.CheckOwnershipResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCheckOwnershipMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service AccountOwnershipService.
   */
  public static final class AccountOwnershipServiceBlockingV2Stub
      extends io.grpc.stub.AbstractBlockingStub<AccountOwnershipServiceBlockingV2Stub> {
    private AccountOwnershipServiceBlockingV2Stub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected AccountOwnershipServiceBlockingV2Stub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new AccountOwnershipServiceBlockingV2Stub(channel, callOptions);
    }

    /**
     */
    public baas.grpc.account.accountownership.CheckOwnershipResponse checkOwnership(baas.grpc.account.accountownership.CheckOwnershipRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCheckOwnershipMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do limited synchronous rpc calls to service AccountOwnershipService.
   */
  public static final class AccountOwnershipServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<AccountOwnershipServiceBlockingStub> {
    private AccountOwnershipServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected AccountOwnershipServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new AccountOwnershipServiceBlockingStub(channel, callOptions);
    }

    /**
     */
    public baas.grpc.account.accountownership.CheckOwnershipResponse checkOwnership(baas.grpc.account.accountownership.CheckOwnershipRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCheckOwnershipMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service AccountOwnershipService.
   */
  public static final class AccountOwnershipServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<AccountOwnershipServiceFutureStub> {
    private AccountOwnershipServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected AccountOwnershipServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new AccountOwnershipServiceFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<baas.grpc.account.accountownership.CheckOwnershipResponse> checkOwnership(
        baas.grpc.account.accountownership.CheckOwnershipRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCheckOwnershipMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_CHECK_OWNERSHIP = 0;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final AsyncService serviceImpl;
    private final int methodId;

    MethodHandlers(AsyncService serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_CHECK_OWNERSHIP:
          serviceImpl.checkOwnership((baas.grpc.account.accountownership.CheckOwnershipRequest) request,
              (io.grpc.stub.StreamObserver<baas.grpc.account.accountownership.CheckOwnershipResponse>) responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        default:
          throw new AssertionError();
      }
    }
  }

  public static final io.grpc.ServerServiceDefinition bindService(AsyncService service) {
    return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
        .addMethod(
          getCheckOwnershipMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              baas.grpc.account.accountownership.CheckOwnershipRequest,
              baas.grpc.account.accountownership.CheckOwnershipResponse>(
                service, METHODID_CHECK_OWNERSHIP)))
        .build();
  }

  private static abstract class AccountOwnershipServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    AccountOwnershipServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return baas.grpc.account.accountownership.AccountOwnershipProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("AccountOwnershipService");
    }
  }

  private static final class AccountOwnershipServiceFileDescriptorSupplier
      extends AccountOwnershipServiceBaseDescriptorSupplier {
    AccountOwnershipServiceFileDescriptorSupplier() {}
  }

  private static final class AccountOwnershipServiceMethodDescriptorSupplier
      extends AccountOwnershipServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    AccountOwnershipServiceMethodDescriptorSupplier(java.lang.String methodName) {
      this.methodName = methodName;
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
      return getServiceDescriptor().findMethodByName(methodName);
    }
  }

  private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

  public static io.grpc.ServiceDescriptor getServiceDescriptor() {
    io.grpc.ServiceDescriptor result = serviceDescriptor;
    if (result == null) {
      synchronized (AccountOwnershipServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new AccountOwnershipServiceFileDescriptorSupplier())
              .addMethod(getCheckOwnershipMethod())
              .build();
        }
      }
    }
    return result;
  }
}
