package rs.nasto.service.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import rs.nasto.profile_service.api.VerificationApi;
import rs.nasto.profile_service.model.ProfileBaseDto;
import rs.nasto.profile_service.model.VerifyRequest;
import rs.nasto.service.service.VerificationService;

import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
public class VerificationController implements VerificationApi {

    private final VerificationService verificationService;

    @Override
    public Mono<ResponseEntity<Boolean>> resendCode(Mono<ProfileBaseDto> profileBaseDto, ServerWebExchange exchange) {
        return profileBaseDto
                .flatMap(verificationService::resendCode)
                .map(ResponseEntity::ok);
    }

    @Override
    @Tag(name = "Verification")
    public Mono<ResponseEntity<Long>> verificationTimeLeftUserIdGet(UUID userId, ServerWebExchange exchange) {
        return verificationService.getRemainingTime(userId)
                .map(ResponseEntity::ok);
    }

    @Override
    @Tag(name = "Verification")
    public Mono<ResponseEntity<Boolean>> verifyCode(Mono<VerifyRequest> verifyRequest, ServerWebExchange exchange) {
        return verifyRequest
                .flatMap(request -> verificationService.verifyCode(
                        request.getUserId(),
                        request.getUserInput()))
                .map(ResponseEntity::ok);
    }
}
