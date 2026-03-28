package rs.nasto.domain.repository;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import rs.nasto.domain.entity.DooDetailsEntity;

import java.util.UUID;

@Repository
public interface DooDetailsRepository extends R2dbcRepository<DooDetailsEntity, UUID> {
}