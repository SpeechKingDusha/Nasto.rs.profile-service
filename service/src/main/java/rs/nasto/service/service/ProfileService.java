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
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import rs.nasto.domain.entity.AddressEntity;
import rs.nasto.domain.entity.BankingDetailsEntity;
import rs.nasto.domain.entity.ProfileDetailsEntity;
import rs.nasto.domain.entity.ProfileEntity;
import rs.nasto.domain.model.*;
import rs.nasto.domain.repository.BankingDetailsRepository;
import rs.nasto.domain.repository.ProfileDetailsRepository;
import rs.nasto.domain.repository.ProfileRepository;
import rs.nasto.location_service.grpc.AddressGrpcRequest;
import rs.nasto.profile.service.integration.location.LocationClient;
import rs.nasto.profile_service.model.*;
import rs.nasto.service.controller.exception.ProfileNotFoundException;
import rs.nasto.service.mapper.EntityMapper;
import rs.nasto.service.message.ProfileEventPublisher;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static rs.nasto.domain.model.AccountType.USER;
import static rs.nasto.domain.model.AddressType.*;
import static rs.nasto.domain.model.OwnerType.BANK;
import static rs.nasto.domain.model.ProfileEventType.VERIFICATION;
import static rs.nasto.domain.model.ProfileStatus.DELETED;
import static rs.nasto.domain.model.ProfileStatus.NEW;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final ProfileDetailsRepository detailsRepository;
    //    private final AddressRepository addressRepository;
    private final BankingDetailsRepository bankingDetailsRepository;
    private final VerificationService verificationService;
    private final EntityMapper entityMapper;
    private final ProfileEventPublisher eventPublisher;
    private final LocationClient locationClient;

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
                        .flatMap(updatedDetails -> saveAddressIfPresent(
                                        request.getDetails().getRegisteredAddress(),
                                        profile.getProfileId().toString(),
                                        OwnerType.USER.getOwnerType(),
                                        REGISTERED
                                )
                                        .doOnNext(address -> updatedDetails.setRegisteredAddressId(address.getId()))
                                        .doOnNext(updatedDetails::setRegisteredAddress)
                                        .thenReturn(updatedDetails)
                        )
                        .flatMap(updatedDetails -> saveAddressIfPresent(
                                        request.getDetails().getActualAddress(),
                                        profile.getProfileId().toString(),
                                        OwnerType.USER.getOwnerType(),
                                        ACTUAL
                                )
                                        .doOnNext(address -> updatedDetails.setActualAddressId(address.getId()))
                                        .doOnNext(updatedDetails::setActualAddress)
                                        .thenReturn(updatedDetails)
                        )
                        .flatMap(updatedDetails -> saveAddressIfPresent(
                                        request.getDetails().getResidentialAddress(),
                                        profile.getProfileId().toString(),
                                        OwnerType.USER.getOwnerType(),
                                        RESIDENTIAL
                                )
                                        .doOnNext(address -> updatedDetails.setResidentialAddressId(address.getId()))
                                        .doOnNext(updatedDetails::setResidentialAddress)
                                        .thenReturn(updatedDetails)
                                        .flatMap(detailsRepository::save)
                        )
                        .flatMap(savedDetails ->
                                saveBankingDetails(request.getDetails().getBankingDetails(), savedDetails.getProfileId())
                                        .doOnNext(savedDetails::setBankingDetails)
                                        .thenReturn(savedDetails)
                        )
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
                                .flatMap(details -> {
                                            Long id = details.getActualAddressId();
                                            if (id == null) {
                                                log.warn("ActualAddressId is null: {}", profileId);
                                                return Mono.just(details);
                                            }
                                            return locationClient.getAddress(details.getActualAddressId())
                                                    .map(entityMapper::proto2Entity)
                                                    .doOnNext(details::setActualAddress)
                                                    .then(Mono.just(details));
                                        }
                                )
                                .flatMap(details -> {
                                            Long id = details.getRegisteredAddressId();
                                            if (id == null) {
                                                log.warn("RegisteredAddressId is null: {}", profileId);
                                                return Mono.just(details);
                                            }
                                            return locationClient.getAddress(details.getRegisteredAddressId())
                                                    .map(entityMapper::proto2Entity)
                                                    .doOnNext(details::setRegisteredAddress)
                                                    .then(Mono.just(details));
                                        }
                                )
                                .flatMap(details -> {
                                            Long id = details.getResidentialAddressId();
                                            if (id == null) {
                                                log.warn("ResidentialAddressId is null: {}", profileId);
                                                return Mono.just(details);
                                            }
                                            return locationClient.getAddress(details.getResidentialAddressId())
                                                    .map(entityMapper::proto2Entity)
                                                    .doOnNext(details::setResidentialAddress)
                                                    .then(Mono.just(details));
                                        }
                                )
                                .flatMap(details -> bankingDetailsRepository.findAllByProfileId(profileId)
                                        .flatMap(bankingDetails -> locationClient.getAddress(bankingDetails.getBankAddressId())
                                                .map(entityMapper::proto2Entity)
                                                .doOnNext(bankingDetails::setBankAddress)
                                                .thenReturn(bankingDetails))
                                        .collectList()
                                        .doOnNext(details::setBankingDetails)
                                        .thenReturn(details)
                                )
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


    private Mono<AddressEntity> saveAddressIfPresent(
            Address address, String ownerId,
            String ownerType, AddressType addressType
    ) {
        if (address == null) return Mono.empty();
//        AddressEntity addressEntity = entityMapper.dto2Entity(address);
        AddressGrpcRequest request = entityMapper.dto2Proto(address, ownerId, ownerType, addressType.getAddressType());
//        return addressRepository.save(addressEntity);
        return locationClient.createAddress(request)
                .map(entityMapper::proto2Entity);
    }

    private Mono<AddressEntity> saveAddressIfPresent(AddressEntity address, String ownerId) {
        if (address == null) return Mono.empty();
//        return addressRepository.save(address);
        return locationClient.createAddress(entityMapper.entity2Proto(address, ownerId, BANK.getOwnerType(), "BANK"))
                .map(entityMapper::proto2Entity);
    }

    private Mono<List<BankingDetailsEntity>> saveBankingDetails(List<BankingDetails> bankingDetailsList, UUID profileId) {
        log.info("Entering saveBankingDetails with list: {}", bankingDetailsList);
        if (bankingDetailsList == null || bankingDetailsList.isEmpty()) {
            log.warn("No banking details to save");
            return Mono.empty();
        }
        return Flux
                .fromIterable(bankingDetailsList)
                .doOnNext(bd -> log.info("Processing banking detail: {}", bd))
                .map(entityMapper::dto2Entity)
                .flatMap(bankingDetailsRepository::save)
                .flatMap(details -> saveAddressIfPresent(details.getBankAddress(), details.getId().toString())
                        .doOnNext(address -> details.setBankAddressId(address.getId()))
                        .doOnNext(details::setBankAddress)
                        .doOnNext(it -> details.setProfileId(profileId))
                        .then(Mono.just(details)))
                .flatMap(bankingDetailsRepository::save)
                .collectList();
    }
}