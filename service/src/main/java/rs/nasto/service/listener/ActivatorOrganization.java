package rs.nasto.service.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import rs.nasto.service.service.ProfileService;

@Slf4j
@Component
@RequiredArgsConstructor
public class ActivatorOrganization {

    private final ProfileService profileService;

    @Scheduled(cron = "${application.activator.jobs: 0 * * * * *}")
    private void activate() {
        log.info("Activator is starting...");

        profileService.activateOrganisations()
                .doOnSuccess(v -> log.info("Activator finished successfully"))
                .doOnError(e -> log.error("Activator failed: {}", e.getMessage()))
                .subscribe();
    }
}
