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
import rs.nasto.profile_service.model.ProfilePageResponse;
import rs.nasto.service.service.ProfileService;

@Slf4j
@RestController
@RequiredArgsConstructor
public class AdminController implements AdminApi {

    private final ProfileService profileService;

    @Override
    @PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
    @Tag(name = "Admin")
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
}
