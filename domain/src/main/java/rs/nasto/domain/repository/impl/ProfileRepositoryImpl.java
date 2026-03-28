package rs.nasto.domain.repository.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import rs.nasto.domain.model.FullProfile;

import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class ProfileRepositoryImpl {

    private final DatabaseClient client;
    private final FullProfileMapper mapper;

    private static final String BASE_SELECT = """
        SELECT p.*, b.*, d.zakonski_zastupnik, d.osnovni_kapital, pr.ime_prezime_vlasnika, pr.jmbg_ili_pasos
        FROM profiles p
        LEFT JOIN pravno_lice_details b ON p.user_id = b.profile_id
        LEFT JOIN doo_details d ON p.user_id = d.profile_id
        LEFT JOIN preduzetnik_details pr ON p.user_id = pr.profile_id
        """;

    public Mono<FullProfile> findFullProfileById(UUID userId) {
        return client.sql(BASE_SELECT + " WHERE p.user_id = :userId")
                .bind("userId", userId)
                .map(mapper) // Теперь ошибка уйдет
                .one();
    }

    public Flux<FullProfile> findAllFull(String status, String type, int size, long offset) {
        DatabaseClient.GenericExecuteSpec spec = client.sql(BASE_SELECT +
                " WHERE (:status IS NULL OR p.status = :status) " +
                " AND (:type IS NULL OR p.account_type = :type) " +
                " LIMIT :size OFFSET :offset");

        // Безопасный биндинг (обрабатываем возможные null)
        if (status != null) spec = spec.bind("status", status);
        else spec = spec.bindNull("status", String.class);

        if (type != null) spec = spec.bind("type", type);
        else spec = spec.bindNull("type", String.class);

        return spec.bind("size", size)
                .bind("offset", offset)
                .map(mapper)
                .all();
    }
}