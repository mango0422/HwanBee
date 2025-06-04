package baas.grpc.account.verification;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.70.0)",
    comments = "Source: verification_transfer.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class VerificationTransferServiceGrpc {

  private VerificationTransferServiceGrpc() {}

  public static final java.lang.String SERVICE_NAME = "VerificationTransferService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<baas.grpc.account.verification.TransferRequest,
      baas.grpc.account.verification.TransferResponse> getSendTransferMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SendTransfer",
      requestType = baas.grpc.account.verification.TransferRequest.class,
      responseType = baas.grpc.account.verification.TransferResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<baas.grpc.account.verification.TransferRequest,
      baas.grpc.account.verification.TransferResponse> getSendTransferMethod() {
    io.grpc.MethodDescriptor<baas.grpc.account.verification.TransferRequest, baas.grpc.account.verification.TransferResponse> getSendTransferMethod;
    if ((getSendTransferMethod = VerificationTransferServiceGrpc.getSendTransferMethod) == null) {
      synchronized (VerificationTransferServiceGrpc.class) {
        if ((getSendTransferMethod = VerificationTransferServiceGrpc.getSendTransferMethod) == null) {
          VerificationTransferServiceGrpc.getSendTransferMethod = getSendTransferMethod =
              io.grpc.MethodDescriptor.<baas.grpc.account.verification.TransferRequest, baas.grpc.account.verification.TransferResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SendTransfer"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  baas.grpc.account.verification.TransferRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  baas.grpc.account.verification.TransferResponse.getDefaultInstance()))
              .setSchemaDescriptor(new VerificationTransferServiceMethodDescriptorSupplier("SendTransfer"))
              .build();
        }
      }
    }
    return getSendTransferMethod;
  }

  private static volatile io.grpc.MethodDescriptor<baas.grpc.account.verification.StatusRequest,
      baas.grpc.account.verification.StatusResponse> getGetStatusMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetStatus",
      requestType = baas.grpc.account.verification.StatusRequest.class,
      responseType = baas.grpc.account.verification.StatusResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<baas.grpc.account.verification.StatusRequest,
      baas.grpc.account.verification.StatusResponse> getGetStatusMethod() {
    io.grpc.MethodDescriptor<baas.grpc.account.verification.StatusRequest, baas.grpc.account.verification.StatusResponse> getGetStatusMethod;
    if ((getGetStatusMethod = VerificationTransferServiceGrpc.getGetStatusMethod) == null) {
      synchronized (VerificationTransferServiceGrpc.class) {
        if ((getGetStatusMethod = VerificationTransferServiceGrpc.getGetStatusMethod) == null) {
          VerificationTransferServiceGrpc.getGetStatusMethod = getGetStatusMethod =
              io.grpc.MethodDescriptor.<baas.grpc.account.verification.StatusRequest, baas.grpc.account.verification.StatusResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetStatus"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  baas.grpc.account.verification.StatusRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  baas.grpc.account.verification.StatusResponse.getDefaultInstance()))
              .setSchemaDescriptor(new VerificationTransferServiceMethodDescriptorSupplier("GetStatus"))
              .build();
        }
      }
    }
    return getGetStatusMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static VerificationTransferServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<VerificationTransferServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<VerificationTransferServiceStub>() {
        @java.lang.Override
        public VerificationTransferServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new VerificationTransferServiceStub(channel, callOptions);
        }
      };
    return VerificationTransferServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports all types of calls on the service
   */
  public static VerificationTransferServiceBlockingV2Stub newBlockingV2Stub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<VerificationTransferServiceBlockingV2Stub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<VerificationTransferServiceBlockingV2Stub>() {
        @java.lang.Override
        public VerificationTransferServiceBlockingV2Stub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new VerificationTransferServiceBlockingV2Stub(channel, callOptions);
        }
      };
    return VerificationTransferServiceBlockingV2Stub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static VerificationTransferServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<VerificationTransferServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<VerificationTransferServiceBlockingStub>() {
        @java.lang.Override
        public VerificationTransferServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new VerificationTransferServiceBlockingStub(channel, callOptions);
        }
      };
    return VerificationTransferServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static VerificationTransferServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<VerificationTransferServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<VerificationTransferServiceFutureStub>() {
        @java.lang.Override
        public VerificationTransferServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new VerificationTransferServiceFutureStub(channel, callOptions);
        }
      };
    return VerificationTransferServiceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void sendTransfer(baas.grpc.account.verification.TransferRequest request,
        io.grpc.stub.StreamObserver<baas.grpc.account.verification.TransferResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSendTransferMethod(), responseObserver);
    }

    /**
     */
    default void getStatus(baas.grpc.account.verification.StatusRequest request,
        io.grpc.stub.StreamObserver<baas.grpc.account.verification.StatusResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetStatusMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service VerificationTransferService.
   */
  public static abstract class VerificationTransferServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return VerificationTransferServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service VerificationTransferService.
   */
  public static final class VerificationTransferServiceStub
      extends io.grpc.stub.AbstractAsyncStub<VerificationTransferServiceStub> {
    private VerificationTransferServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected VerificationTransferServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new VerificationTransferServiceStub(channel, callOptions);
    }

    /**
     */
    public void sendTransfer(baas.grpc.account.verification.TransferRequest request,
        io.grpc.stub.StreamObserver<baas.grpc.account.verification.TransferResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSendTransferMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void getStatus(baas.grpc.account.verification.StatusRequest request,
        io.grpc.stub.StreamObserver<baas.grpc.account.verification.StatusResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetStatusMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service VerificationTransferService.
   */
  public static final class VerificationTransferServiceBlockingV2Stub
      extends io.grpc.stub.AbstractBlockingStub<VerificationTransferServiceBlockingV2Stub> {
    private VerificationTransferServiceBlockingV2Stub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected VerificationTransferServiceBlockingV2Stub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new VerificationTransferServiceBlockingV2Stub(channel, callOptions);
    }

    /**
     */
    public baas.grpc.account.verification.TransferResponse sendTransfer(baas.grpc.account.verification.TransferRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSendTransferMethod(), getCallOptions(), request);
    }

    /**
     */
    public baas.grpc.account.verification.StatusResponse getStatus(baas.grpc.account.verification.StatusRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetStatusMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do limited synchronous rpc calls to service VerificationTransferService.
   */
  public static final class VerificationTransferServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<VerificationTransferServiceBlockingStub> {
    private VerificationTransferServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected VerificationTransferServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new VerificationTransferServiceBlockingStub(channel, callOptions);
    }

    /**
     */
    public baas.grpc.account.verification.TransferResponse sendTransfer(baas.grpc.account.verification.TransferRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSendTransferMethod(), getCallOptions(), request);
    }

    /**
     */
    public baas.grpc.account.verification.StatusResponse getStatus(baas.grpc.account.verification.StatusRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetStatusMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service VerificationTransferService.
   */
  public static final class VerificationTransferServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<VerificationTransferServiceFutureStub> {
    private VerificationTransferServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected VerificationTransferServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new VerificationTransferServiceFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<baas.grpc.account.verification.TransferResponse> sendTransfer(
        baas.grpc.account.verification.TransferRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSendTransferMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<baas.grpc.account.verification.StatusResponse> getStatus(
        baas.grpc.account.verification.StatusRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetStatusMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_SEND_TRANSFER = 0;
  private static final int METHODID_GET_STATUS = 1;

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
        case METHODID_SEND_TRANSFER:
          serviceImpl.sendTransfer((baas.grpc.account.verification.TransferRequest) request,
              (io.grpc.stub.StreamObserver<baas.grpc.account.verification.TransferResponse>) responseObserver);
          break;
        case METHODID_GET_STATUS:
          serviceImpl.getStatus((baas.grpc.account.verification.StatusRequest) request,
              (io.grpc.stub.StreamObserver<baas.grpc.account.verification.StatusResponse>) responseObserver);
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
          getSendTransferMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              baas.grpc.account.verification.TransferRequest,
              baas.grpc.account.verification.TransferResponse>(
                service, METHODID_SEND_TRANSFER)))
        .addMethod(
          getGetStatusMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              baas.grpc.account.verification.StatusRequest,
              baas.grpc.account.verification.StatusResponse>(
                service, METHODID_GET_STATUS)))
        .build();
  }

  private static abstract class VerificationTransferServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    VerificationTransferServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return baas.grpc.account.verification.VerificationTransferProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("VerificationTransferService");
    }
  }

  private static final class VerificationTransferServiceFileDescriptorSupplier
      extends VerificationTransferServiceBaseDescriptorSupplier {
    VerificationTransferServiceFileDescriptorSupplier() {}
  }

  private static final class VerificationTransferServiceMethodDescriptorSupplier
      extends VerificationTransferServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    VerificationTransferServiceMethodDescriptorSupplier(java.lang.String methodName) {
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
      synchronized (VerificationTransferServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new VerificationTransferServiceFileDescriptorSupplier())
              .addMethod(getSendTransferMethod())
              .addMethod(getGetStatusMethod())
              .build();
        }
      }
    }
    return result;
  }
}
