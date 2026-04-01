package rs.nasto.domain.repository;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import rs.nasto.domain.entity.ProfileEntity;

import java.util.UUID;

@Repository
public interface ProfileRepository extends R2dbcRepository<ProfileEntity, UUID>, CustomProfileRepository {
    // Здесь можно добавлять кастомные методы, например:
    // Flux<Profile> findByState(String state);
}