package rs.nasto.service.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import rs.nasto.domain.entity.ProfileDetailsEntity;
import rs.nasto.domain.entity.ProfileEntity;
import rs.nasto.domain.model.AccountType;
import rs.nasto.domain.model.ProfileEvent;
import rs.nasto.domain.model.ProfileStatus;
import rs.nasto.domain.repository.ProfileDetailsRepository;
import rs.nasto.domain.repository.ProfileRepository;
import rs.nasto.profile.service.integration.billing.BillingClient;
import rs.nasto.profile.service.integration.location.LocationClient;
import rs.nasto.profile_service.model.*;
import rs.nasto.service.controller.exception.ProfileNotFoundException;
import rs.nasto.service.mapper.EntityMapper;
import rs.nasto.service.message.ProfileEventPublisher;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static rs.nasto.domain.model.AccountType.USER;
import static rs.nasto.domain.model.ProfileEventType.VERIFICATION;
import static rs.nasto.domain.model.ProfileStatus.DELETED;
import static rs.nasto.domain.model.ProfileStatus.NEW;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final ProfileDetailsRepository detailsRepository;
    private final VerificationService verificationService;
    private final EntityMapper entityMapper;
    private final ProfileEventPublisher eventPublisher;
    private final LocationClient locationClient;
    private final BillingClient billingClient;

    public Mono<Void> activateOrganisations() {
        return profileRepository.bulkActivateOrganisations().then();
    }

    public Mono<ProfileBaseDto> createInitialProfile(UUID profileId, String email, String phoneNumber) {
        return profileRepository.findById(profileId)
                .switchIfEmpty(Mono.defer(() -> {
                    LocalDateTime now = LocalDateTime.now();
                    ProfileEntity newProfile = ProfileEntity.builder()
                            .profileId(profileId)
                            .state(NEW.getProfileStatus())
                            .accountType(USER.getAccountType())
                            .email(email)
                            .phoneNumber(phoneNumber)
                            .createdAt(now)
                            .updatedAt(now)
                            .isNew(true)
                            .build();
                    return profileRepository.save(newProfile)
                            .flatMap(savedProfile -> {
                                ProfileDetailsEntity emptyDetails = ProfileDetailsEntity.builder()
                                        .profileId(profileId)
                                        .isNew(true)
                                        .build();
                                return detailsRepository.save(emptyDetails)
                                        .thenReturn(savedProfile);
                            });
                }))
                .doOnSuccess(p -> log.info("Initial profile processed for userId: {}", profileId))
                .map(entityMapper::entity2Dto);
    }

    @Transactional
    public Mono<FullProfileDto> submitProfile(UUID profileId, ProfileSubmissionDto request) {
        return profileRepository.findById(profileId)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found")))
                .map(profile -> entityMapper.updateProfile(profile, request))
                .flatMap(profileRepository::save)
                .flatMap(profile -> detailsRepository.findById(profileId)
                                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile details not found")))
                                .map(existingDetails -> entityMapper.updateDetails(existingDetails, request.getDetails()))
                                .flatMap(detailsRepository::save)
                                .flatMap(savedDetails ->
                                        verificationService.generateCode()
                                                .flatMap(code -> Mono.when(
                                                        eventPublisher.publishProfileEvent(
                                                                new ProfileEvent(
                                                                        profile.getId(),
                                                                        AccountType.valueOf(profile.getAccountType()),
                                                                        ProfileStatus.valueOf(profile.getState()),
                                                                        profile.getEmail(),
                                                                        code,
                                                                        profile.getPhoneNumber(),
                                                                        profile.getSenderType(),
                                                                        VERIFICATION
                                                                )),
                                                        verificationService.saveCode(profileId.toString(), code)
                                                ).thenReturn(savedDetails))
                                )
                                .map(savedDetails -> entityMapper.entity2Dto(profile, savedDetails))
                );
    }

    public Mono<FullProfileDto> getProfileById(UUID profileId) {
        return profileRepository.findById(profileId)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found")))
                .flatMap(profile ->
                        detailsRepository.findById(profileId)
                                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile details not found")))
                                .map(details -> entityMapper.entity2Dto(profile, details))
                );
    }

    @Transactional
    public Mono<Boolean> changeStatus(UUID profileId, ProfileStatus status) {
        return profileRepository.findById(profileId)
                .switchIfEmpty(Mono.error(new ProfileNotFoundException("Profile not found: " + profileId)))
                .map(profile -> {
                    profile.setNew(false);
                    profile.setState(status.getProfileStatus());
                    return profile;
                })
                .flatMap(profileRepository::save)
                .then(Mono.just(true))
                .doOnError(e -> log.error("Error updating profile status: {}", e.getMessage()))
                .onErrorReturn(false);
    }

    @Transactional
    public Mono<Boolean> logicalDeleteById(UUID profileId) {
        return changeStatus(profileId, DELETED);
    }

    @Transactional
    public Mono<Boolean> deleteById(UUID profileId) {
        return profileRepository.deleteById(profileId)
                .then(Mono.just(true));
    }

    public Mono<ProfilePageResponse> getProfilesPage(int page, int size, String status, String accountType, String fullName, String taxId, String email) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        return Mono.zip(
                profileRepository.countByFilters(status, accountType, fullName, taxId, email),
                profileRepository.findAllFull(status, accountType, fullName, taxId, email, pageable).collectList()
        ).map(tuple -> {
            Long totalElements = tuple.getT1();
            List<ProfileEntity> entities = tuple.getT2();

            List<FullProfileDto> dtos = entities.stream()
                    .map(entityMapper::toFullProfileDto)
                    .toList();

            int totalPages = (int) Math.ceil((double) totalElements / size);

            ProfilePageResponse response = new ProfilePageResponse();
            response.setContent(dtos);
            response.setTotalElements(totalElements);
            response.setTotalPages(totalPages);
            response.setSize(size);
            response.setNumber(page);
            response.setLast((page + 1) >= totalPages);

            return response;
        });
    }

}