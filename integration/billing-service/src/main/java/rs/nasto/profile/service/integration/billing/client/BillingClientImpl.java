package rs.nasto.profile.service.integration.billing.client;

import com.example.billing.grpc.*;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.MoreExecutors;
import com.google.protobuf.Empty;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import rs.nasto.profile.service.integration.billing.BillingClient;

import java.util.concurrent.CompletableFuture;

@Service
public class BillingClientImpl implements BillingClient {

    @GrpcClient("billing-service")
    private BankingServiceGrpc.BankingServiceFutureStub bankingStub;

    @GrpcClient("billing-service")
    private BankDirectoryServiceGrpc.BankDirectoryServiceFutureStub directoryStub;

    @Override
    public Mono<BankingDetailsList> listByProfile(String profileId) {
        ListBankingDetailsRequest request = ListBankingDetailsRequest.newBuilder()
                .setProfileId(profileId)
                .build();
        return Mono.fromFuture(() -> toCompletableFuture(bankingStub.listBankingDetails(request)));
    }

    @Override
    public Mono<BankingDetailsResponse> getByIban(String iban) {
        GetByIbanRequest request = GetByIbanRequest.newBuilder()
                .setIban(iban)
                .build();
        return Mono.fromFuture(() -> toCompletableFuture(bankingStub.getBankingDetailsByIban(request)));
    }

    @Override
    public Mono<BankingDetailsResponse> create(CreateBankingDetailsRequest request) {
        return Mono.fromFuture(() -> toCompletableFuture(bankingStub.createBankingDetails(request)));
    }

    @Override
    public Mono<BankingDetailsResponse> update(UpdateBankingDetailsRequest request) {
        return Mono.fromFuture(() -> toCompletableFuture(bankingStub.updateBankingDetails(request)));
    }

    @Override
    public Mono<Empty> delete(String iban) {
        GetByIbanRequest request = GetByIbanRequest.newBuilder()
                .setIban(iban)
                .build();
        return Mono.fromFuture(() -> toCompletableFuture(bankingStub.deleteBankingDetails(request)));
    }

    @Override
    public Mono<BankInfoResponse> getBankByBic(String bic) {
        GetByBicRequest request = GetByBicRequest.newBuilder()
                .setBic(bic)
                .build();
        return Mono.fromFuture(() -> toCompletableFuture(directoryStub.getBankByBic(request)));
    }

    /**
     * Конвертер из Guava ListenableFuture в Java CompletableFuture для Reactor.
     */
    private <T> CompletableFuture<T> toCompletableFuture(ListenableFuture<T> future) {
        CompletableFuture<T> completableFuture = new CompletableFuture<>();
        Futures.addCallback(future, new FutureCallback<T>() {
            @Override
            public void onSuccess(T result) {
                completableFuture.complete(result);
            }

            @Override
            public void onFailure(Throwable t) {
                completableFuture.completeExceptionally(t);
            }
        }, MoreExecutors.directExecutor());
        return completableFuture;
    }
}
