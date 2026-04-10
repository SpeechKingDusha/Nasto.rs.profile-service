package rs.nasto.domain.repository;

import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;
import rs.nasto.domain.entity.ProfileEntity;

import java.util.UUID;

@Repository
public interface ProfileRepository extends R2dbcRepository<ProfileEntity, UUID>, CustomProfileRepository {
    // Здесь можно добавлять кастомные методы, например:
    // Flux<Profile> findByState(String state);
    @Modifying
    @Transactional
    @Query("UPDATE profiles SET state = 'ACTIVE' WHERE state = 'APPROVED' AND account_type IN ('ORGANIZATION', 'SOLE_PROPRIETOR')")
    Mono<Integer> bulkActivateOrganisations();
}