package rs.nasto.profile.service.integration.location.client;

import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import rs.nasto.location_service.grpc.AddressGrpcResponse;
import rs.nasto.location_service.grpc.GetAddressRequest;
import rs.nasto.location_service.grpc.ReactorLocationInternalServiceGrpc;
import rs.nasto.profile.service.integration.location.LocationClient;

@Service
@RequiredArgsConstructor
public class LocationGrpcClient implements LocationClient {

    @GrpcClient("location-service")
    private ReactorLocationInternalServiceGrpc.ReactorLocationInternalServiceStub stub;

    @Override
    public Mono<AddressGrpcResponse> getAddress(Long id) {
        GetAddressRequest request = GetAddressRequest.newBuilder()
                .setId(id)
                .build();

        return stub.getAddress(Mono.just(request));
    }

    @Override
    public Mono<AddressGrpcResponse> createAddress(rs.nasto.location_service.grpc.AddressGrpcRequest request) {
        return stub.createAddress(Mono.just(request));
    }
}