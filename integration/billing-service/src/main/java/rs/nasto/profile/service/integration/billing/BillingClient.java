package rs.nasto.profile.service.integration.billing;

import com.example.billing.grpc.*;
import com.google.protobuf.Empty;
import reactor.core.publisher.Mono;

public interface BillingClient {

    /**
     * Получить список всех реквизитов (возвращает объект-обертку из proto)
     */
    Mono<BankingDetailsList> listByProfile(String profileId);

    /**
     * Получить конкретные реквизиты
     */
    Mono<BankingDetailsResponse> getByIban(String iban);

    /**
     * Создать — здесь можно передать сразу готовый gRPC Request
     */
    Mono<BankingDetailsResponse> create(CreateBankingDetailsRequest request);

    /**
     * Обновить
     */
    Mono<BankingDetailsResponse> update(UpdateBankingDetailsRequest request);

    /**
     * Удалить
     */
    Mono<Empty> delete(String iban);

    /**
     * Справочник банков
     */
    Mono<BankInfoResponse> getBankByBic(String bic);
}
