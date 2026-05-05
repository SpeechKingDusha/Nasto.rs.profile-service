package rs.nasto.service.message;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import rs.nasto.domain.model.ProfileEvent;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProfileEventPublisher {

    private final StreamBridge streamBridge;

    /**
     * Отправляет событие об изменении статуса профиля (ожидание активации).
     */
    public Mono<Void> publishProfileEvent(ProfileEvent event) {
        return sendEvent("profilePending-out-0", event);
    }

    /**
     * Отправляет событие на удаление адресов.
     */
    public Mono<Void> publishDeleteAddressesEvent(ProfileEvent event) {
        return sendEvent("deleteAddresses-out-0", event);
    }

    /**
     * Отправляет событие на удаление банковских реквизитов.
     */
    public Mono<Void> publishDeleteBankDetailsEvent(ProfileEvent event) {
        return sendEvent("deleteBankDetails-out-0", event);
    }

    private Mono<Void> sendEvent(String bindingName, ProfileEvent event) {
        return Mono.fromCallable(() -> {
                    log.info("Publishing event {} to {} for userId: {}",
                            event.eventType(), bindingName, event.userId());

                    return streamBridge.send(bindingName, event);
                })
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(sent -> {
                    if (sent) {
                        log.debug("Event successfully sent to {}", bindingName);
                        return Mono.empty();
                    } else {
                        return Mono.error(new RuntimeException("Broker rejected the message for " + bindingName));
                    }
                })
                .doOnError(e -> log.error("Failed to publish event for userId {}: {}", event.userId(), e.getMessage()))
                .then();
    }
}
