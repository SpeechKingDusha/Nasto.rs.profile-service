package rs.nasto.domain.repository;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import rs.nasto.domain.entity.ProfileEntity;
import rs.nasto.domain.model.FullProfile;

import java.util.UUID;

public interface ProfileRepository extends R2dbcRepository<ProfileEntity, UUID> {
}
