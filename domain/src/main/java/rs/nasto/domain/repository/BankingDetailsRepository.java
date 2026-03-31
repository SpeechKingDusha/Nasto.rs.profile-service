package rs.nasto.domain.repository;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import rs.nasto.domain.entity.BankingDetailsEntity;

import java.util.UUID;

@Repository
public interface BankingDetailsRepository extends R2dbcRepository<BankingDetailsEntity, Long> {

    // Найти все счета пользователя
    Flux<BankingDetailsEntity> findAllByProfileId(UUID profileId);

    // Найти основной счет пользователя
    Mono<BankingDetailsEntity> findByProfileIdAndIsPrimaryTrue(UUID profileId);
}