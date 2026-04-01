package rs.nasto.domain.repository;

import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import rs.nasto.domain.entity.ProfileEntity;

public interface CustomProfileRepository {
    Mono<Long> countByFilters(String status, String accountType, String fullName, String taxId, String email);

    Flux<ProfileEntity> findAllFull(String status, String accountType, String fullName, String taxId, String email, Pageable pageable);
}