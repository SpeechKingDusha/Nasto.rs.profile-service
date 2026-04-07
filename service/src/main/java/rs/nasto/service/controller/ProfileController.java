package rs.nasto.service.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import rs.nasto.profile_service.api.ProfileApi;
import rs.nasto.profile_service.model.FullProfileDto;
import rs.nasto.profile_service.model.ProfileSubmissionDto;
import rs.nasto.service.service.ProfileService;

import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
public class ProfileController implements ProfileApi {

    private final ProfileService profileService;


    @Override
    @Tag(name = "Profile")
    public Mono<ResponseEntity<FullProfileDto>> profilesUserIdSubmitPost(UUID userId, Mono<ProfileSubmissionDto> profileSubmissionDto, ServerWebExchange exchange) {
        log.info("User {} is submitting/updating profile details", userId);

        return profileSubmissionDto
                .flatMap(details -> profileService.submitProfile(userId, details))
                .map(dto -> {
                    log.info("Profile successfully updated for user: {}", userId);
                    return ResponseEntity.ok(dto);
                })
                .doOnError(e -> log.error("Failed to submit profile for user {}: {}", userId, e.getMessage()));
    }

    @Override
    @Tag(name = "Profile")
    public Mono<ResponseEntity<FullProfileDto>> profilesUserIdGet(UUID userId, ServerWebExchange exchange) {
        log.debug("Fetching profile details for user: {}", userId);

        return profileService.getProfileById(userId)
                .map(dto -> {
                    log.debug("Profile found for user: {}", userId);
                    return ResponseEntity.ok(dto);
                })
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("Profile not found for user: {}", userId);
                    return Mono.empty();
                }));
    }

}
