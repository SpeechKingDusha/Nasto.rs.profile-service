package rs.nasto.domain.repository;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import rs.nasto.domain.entity.AddressEntity;

@Repository
public interface AddressRepository extends R2dbcRepository<AddressEntity, Long> {

    Flux<AddressEntity> findAllByCity(String city);
}