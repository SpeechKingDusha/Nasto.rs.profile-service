package rs.nasto.domain.repository;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import rs.nasto.domain.entity.ImageEntity;

import java.util.UUID;

@Repository
public interface ImageRepository extends R2dbcRepository<ImageEntity, Long> {
    Flux<ImageEntity> findAllByOwnerIdAndOwnerTypeOrderBySortOrderAsc(UUID ownerId, String ownerType);
}
