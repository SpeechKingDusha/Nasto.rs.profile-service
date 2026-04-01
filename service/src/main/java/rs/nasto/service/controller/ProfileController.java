package rs.nasto.service.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import rs.nasto.profile_service.api.AdminApi;
import rs.nasto.profile_service.api.ProfileApi;
import rs.nasto.profile_service.api.UserActionsApi;
import rs.nasto.profile_service.model.FullProfileDto;
import rs.nasto.profile_service.model.ProfilePageResponse;
import rs.nasto.profile_service.model.ProfileSubmissionDto;
import rs.nasto.service.service.ProfileService;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class ProfileController implements ProfileApi, AdminApi, UserActionsApi {

    private final ProfileService profileService;

    @Override
    public Mono<ResponseEntity<ProfilePageResponse>> listProfiles(
            Integer page,
            Integer size,
            String status,
            String accountType,
            String fullName,
            String taxId,
            String email,
            ServerWebExchange exchange) {

        return profileService.getProfilesPage(page, size, status, accountType, fullName, taxId, email)
                .map(pageResponse -> {
                    ProfilePageResponse response = new ProfilePageResponse();
                    response.setContent(pageResponse.getContent());
                    response.setTotalElements(pageResponse.getTotalElements());
                    response.setTotalPages(pageResponse.getTotalPages());
                    response.setLast(pageResponse.getLast());
                    return ResponseEntity.ok(response);
                });
    }


    @Override
    public Mono<ResponseEntity<FullProfileDto>> profilesUserIdSubmitPost(UUID userId, Mono<ProfileSubmissionDto> profileSubmissionDto, ServerWebExchange exchange) {
        return profileSubmissionDto
                .flatMap(details -> profileService.submitProfile(userId, details))
                .map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<FullProfileDto>> profilesUserIdGet(UUID userId, ServerWebExchange exchange) {
        return profileService.getProfileById(userId)
                .map(ResponseEntity::ok);
    }
}