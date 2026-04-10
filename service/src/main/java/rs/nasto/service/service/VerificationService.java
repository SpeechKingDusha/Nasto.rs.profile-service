package rs.nasto.service.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import rs.nasto.domain.dto.VerificationState;
import rs.nasto.domain.entity.ProfileEntity;
import rs.nasto.domain.model.AccountType;
import rs.nasto.domain.model.ProfileEvent;
import rs.nasto.domain.model.ProfileEventType;
import rs.nasto.domain.model.ProfileStatus;
import rs.nasto.domain.repository.ProfileRepository;
import rs.nasto.profile_service.model.ProfileBaseDto;
import rs.nasto.service.mapper.EntityMapper;
import rs.nasto.service.message.ProfileEventPublisher;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static rs.nasto.domain.model.AccountType.USER;
import static rs.nasto.domain.model.ProfileEventType.ACTIVATION;
import static rs.nasto.domain.model.ProfileEventType.VERIFICATION;
import static rs.nasto.domain.model.ProfileStatus.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationService {

    private final ReactiveRedisTemplate<String, VerificationState> redisTemplate;
    private final EntityMapper mapper;
    private final ProfileRepository profileRepository;
    private final SecureRandom secureRandom = new SecureRandom();
    private final ProfileEventPublisher eventPublisher;

    public Mono<String> generateCode() {
        return Mono
                .just(IntStream.range(0, 8)
                        .mapToObj(i -> String.valueOf(secureRandom.nextInt(10)))
                        .collect(Collectors.joining())
                );
    }

    public Mono<Boolean> saveCode(String userId, String code) {
        String key = "auth:code:" + userId;
        VerificationState state = new VerificationState(code, 0);

        return redisTemplate.opsForValue()
                .set(key, state, Duration.ofMinutes(5));
    }

    public Mono<Long> getRemainingTime(UUID userId) {
        String key = "auth:code:" + userId;
        return redisTemplate.getExpire(key)
                .map(duration -> {
                    long seconds = duration.getSeconds();
                    return seconds > 0 ? seconds : 0L;
                });
    }

    @Transactional
    public Mono<Boolean> verifyCode(UUID userId, String userInput) {
        return profileRepository.findById(userId)
                .doOnNext(pe -> pe.setNew(false))
                .flatMap(pe -> redisTemplate.opsForValue().get("auth:code:" + pe.getId())
                        .flatMap(state -> activateProfileIfNeed(state, userInput, pe))
                        .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.GONE, "Код истек или неверный")))
                        .flatMap(activeProfile -> redisTemplate.delete("auth:code:" + activeProfile.getId()))
                        .thenReturn(true));
    }

    private Mono<ProfileEntity> activateProfileIfNeed(VerificationState state, String userInput, ProfileEntity profile) {
        String redisKey = "auth:code:" + profile.getId();
        return state.getCode().equals(userInput)
                ? activateProfile(profile)
                : Mono.just(state.getAttempts() + 1)
                .flatMap(attempts -> attempts >= 3
                        ? redisTemplate.delete(redisKey)
                        .then(initiateVerification(profile))
                        : redisTemplate.getExpire(redisKey)
                        .flatMap(remainingTtl -> redisTemplate.opsForValue().set(
                                redisKey, new VerificationState(state.getCode(), attempts), remainingTtl)
                        )
                )
                .then(Mono.empty());
    }


    public Mono<Void> initiateVerification(ProfileEntity profile) {
        return generateCode()
                .flatMap(newCode -> saveCode(profile.getId().toString(), newCode)
                        .then(eventPublisher.publishProfileEvent(
                                        createProfileEvent(profile, newCode, VERIFICATION)
                                )
                        )
                );
    }

    public Mono<Boolean> resendCode(ProfileBaseDto profile) {
        return generateCode()
                .flatMap(newCode -> Mono.just(mapper.dto2Entity(profile))
                        .flatMap(pe -> saveCode(pe.getId().toString(), newCode)
                                .then(eventPublisher.publishProfileEvent(
                                                        createProfileEvent(pe, newCode, VERIFICATION)
                                                )
                                                .doOnSuccess(v ->
                                                        log.info("Resent verification code for user: {}", pe.getId())
                                                )
                                )
                        )
                ).thenReturn(true);
    }

    public Mono<Void> approveOrganization(UUID profileId) {
        return profileRepository.findById(profileId)
                .doOnNext(pe -> pe.setNew(false))
                .flatMap(this::activateProfile)
                .then();
    }

    @Transactional
    public Mono<ProfileEntity> activateProfile(ProfileEntity profile) {

        return Mono.just(profile)
                .doOnNext(pe -> pe.setState(
                        USER.getAccountType().equals(pe.getAccountType())
                                ? ACTIVE.getProfileStatus()
                                : pe.getState().equals(MODERATION.getProfileStatus())
                                ? APPROVED.getProfileStatus()
                                : MODERATION.getProfileStatus()
                ))
                .flatMap(profileRepository::save)
                .flatMap(pe -> eventPublisher.publishProfileEvent(
                                        createProfileEvent(pe, null, pe.getState().equals(ACTIVE.getProfileStatus())
                                                ? ACTIVATION
                                                : ProfileEventType.MODERATION)
                                )
                                .thenReturn(pe)
                );
    }

    private static ProfileEvent createProfileEvent(ProfileEntity pe, String code, ProfileEventType eventType) {
        log.debug("Create Event:{} for {}", eventType, pe);
        return new ProfileEvent(
                pe.getProfileId(),
                AccountType.valueOf(pe.getAccountType()),
                ProfileStatus.valueOf(pe.getState()),
                pe.getEmail(),
                code,
                pe.getPhoneNumber(),
                pe.getSenderType(),
                eventType
        );
    }

}
