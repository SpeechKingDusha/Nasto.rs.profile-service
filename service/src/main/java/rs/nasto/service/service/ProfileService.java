package rs.nasto.service.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import rs.nasto.domain.entity.ProfileEntity;
import rs.nasto.domain.model.AccountType;
import rs.nasto.domain.model.ProfileStatus;
import rs.nasto.domain.model.FullProfile;
import rs.nasto.domain.repository.DooDetailsRepository;
import rs.nasto.domain.repository.PravnoLiceDetailsRepository;
import rs.nasto.domain.repository.PreduzetnikDetailsRepository;
import rs.nasto.domain.repository.ProfileRepository;
import rs.nasto.domain.repository.impl.ProfileRepositoryImpl;
import rs.nasto.profile_service.model.ProfileSubmissionDto;
import rs.nasto.service.mapper.EntityMapper;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final ProfileRepositoryImpl profileCustomRepository;
    private final PravnoLiceDetailsRepository baseDetailsRepository;
    private final DooDetailsRepository dooRepository;
    private final PreduzetnikDetailsRepository preduzetnikRepository;

    private final EntityMapper entityMapper;

    @Transactional
    public Mono<Void> submitProfile(UUID userId, ProfileSubmissionDto dto) {
        return Mono.empty();
    }


    public Mono<ProfileEntity> createInitialProfile(UUID userId) {
        ProfileEntity entity = ProfileEntity.builder()
                .userId(userId)
                .status(ProfileStatus.NEW)
                .accountType(AccountType.USER)
                .newEntity(true)
                .build();

        return profileRepository.save(entity)
                .doOnSuccess(p -> log.info("Initial profile created for userId: {}", userId))
                .onErrorResume(e -> {
                    log.warn("Profile already exists for userId: {}, skipping. Error: {}", userId, e.getMessage());
                    return Mono.empty();
                });
    }
}