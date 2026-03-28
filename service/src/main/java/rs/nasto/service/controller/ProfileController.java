package rs.nasto.service.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import rs.nasto.profile_service.api.AdminActionsApi;
import rs.nasto.profile_service.api.ProfileApi;
import rs.nasto.profile_service.api.UserActionsApi;
import rs.nasto.profile_service.model.FullProfileDto;
import rs.nasto.profile_service.model.ListProfiles200Response;
import rs.nasto.profile_service.model.ProfileSubmissionDto;
import rs.nasto.service.mapper.ApiMapper;
import rs.nasto.service.service.ProfileService;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class ProfileController implements ProfileApi, AdminActionsApi, UserActionsApi {

    private final ProfileService profileService;
    private final ApiMapper apiMapper;


    @Override
    public Mono<ResponseEntity<ListProfiles200Response>> listProfiles(Integer page, Integer size, String status, String accountType, ServerWebExchange exchange) {
        return AdminActionsApi.super.listProfiles(page, size, status, accountType, exchange);
    }

    @Override
    public Mono<ResponseEntity<FullProfileDto>> profilesUserIdSubmitPost(UUID userId, Mono<ProfileSubmissionDto> profileSubmissionDto, ServerWebExchange exchange) {
        return UserActionsApi.super.profilesUserIdSubmitPost(userId, profileSubmissionDto, exchange);
    }

    @Override
    public Mono<ResponseEntity<Void>> profilesUserIdDelete(UUID userId, ServerWebExchange exchange) {
        return ProfileApi.super.profilesUserIdDelete(userId, exchange);
    }

    @Override
    public Mono<ResponseEntity<FullProfileDto>> profilesUserIdGet(UUID userId, ServerWebExchange exchange) {
        return ProfileApi.super.profilesUserIdGet(userId, exchange);
    }
}