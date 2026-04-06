package rs.nasto.service.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import rs.nasto.profile_service.api.AdminApi;
import rs.nasto.profile_service.api.ProfileApi;
import rs.nasto.profile_service.api.UserActionsApi;
import rs.nasto.profile_service.api.VerificationApi;
import rs.nasto.profile_service.model.*;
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
    @Tag(name="Admin")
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
    @Tag(name="Profile")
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
    @Tag(name="Profile")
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
    @Tag(name="Verification")
    public Mono<ResponseEntity<Boolean>> resendCode(Mono<ResendCodeRequest> resendCodeRequest, ServerWebExchange exchange) {
        return resendCodeRequest
                .flatMap(code -> verificationService.resendCode(code.getUserId(), code.getEmail()))
                .map(ResponseEntity::ok);
    }

    @Override
    @Tag(name="Verification")
    public Mono<ResponseEntity<Long>> verificationTimeLeftUserIdGet(UUID userId, ServerWebExchange exchange) {
        return verificationService.getRemainingTime(userId)
                .map(ResponseEntity::ok);
    }

    @Override
    @Tag(name="Verification")
    public Mono<ResponseEntity<Boolean>> verifyCode(Mono<VerifyRequest> verifyRequest, ServerWebExchange exchange) {
        return verifyRequest
                .flatMap(request -> verificationService.verifyCode(
                        request.getUserId(),
                        request.getUserInput()))
                .map(ResponseEntity::ok);
    }

}
