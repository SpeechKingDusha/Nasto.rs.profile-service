package rs.nasto.service.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; // 1. Импорт логгера
import org.springframework.boot.autoconfigure.security.saml2.Saml2RelyingPartyProperties;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.security.access.prepost.PreAuthorize;
import reactor.core.publisher.Mono;
import rs.nasto.profile_service.api.AdminApi;
import rs.nasto.profile_service.api.ProfileApi;
import rs.nasto.profile_service.api.UserActionsApi;
import rs.nasto.profile_service.api.VerificationApi;
import rs.nasto.profile_service.model.FullProfileDto;
import rs.nasto.profile_service.model.ProfilePageResponse;
import rs.nasto.profile_service.model.ProfileSubmissionDto;
import rs.nasto.profile_service.model.VerifyRequest;
import rs.nasto.service.service.ProfileService;
import rs.nasto.service.service.VerificationService;

import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
public class ProfileController implements ProfileApi, AdminApi, UserActionsApi, VerificationApi {

    private final ProfileService profileService;
    private final VerificationService verificationService;

    @Override
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    public Mono<ResponseEntity<ProfilePageResponse>> listProfiles(
            Integer page,
            Integer size,
            String status,
            String accountType,
            String fullName,
            String taxId,
            String email,
            ServerWebExchange exchange) {

        log.info("Admin request: listProfiles [page={}, size={}, status={}, type={}, name={}, taxId={}]",
                page, size, status, accountType, fullName, taxId);

        return profileService.getProfilesPage(page, size, status, accountType, fullName, taxId, email)
                .map(pageResponse -> {
                    log.debug("Found {} profiles for current page", pageResponse.getContent().size());

                    ProfilePageResponse response = new ProfilePageResponse();
                    response.setContent(pageResponse.getContent());
                    response.setTotalElements(pageResponse.getTotalElements());
                    response.setTotalPages(pageResponse.getTotalPages());
                    response.setLast(pageResponse.getLast());
                    return ResponseEntity.ok(response);
                })
                .doOnError(e -> log.error("Error while fetching profiles page: {}", e.getMessage()));
    }


    @Override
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

    @Override
    public Mono<ResponseEntity<Long>> verificationTimeLeftUserIdGet(UUID userId, ServerWebExchange exchange) {
        return verificationService.getRemainingTime(userId)
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<Boolean>> verifyCode(Mono<VerifyRequest> verifyRequest, ServerWebExchange exchange) {
        return verifyRequest
                .flatMap(request ->  verificationService.verifyCode(
                        request.getUserId(),
                        request.getUserInput()))
                .map(ResponseEntity::ok);
    }
}
