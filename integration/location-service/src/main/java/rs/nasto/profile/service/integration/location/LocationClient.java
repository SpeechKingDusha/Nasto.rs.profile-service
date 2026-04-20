package rs.nasto.profile.service.integration.location;

import reactor.core.publisher.Mono;
import rs.nasto.location_service.grpc.AddressGrpcRequest;
import rs.nasto.location_service.grpc.AddressGrpcResponse;

public interface LocationClient {
    Mono<AddressGrpcResponse> getAddress(Long id);

    Mono<AddressGrpcResponse> createAddress(AddressGrpcRequest request);
}

