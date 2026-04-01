package rs.nasto.domain.repository.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.r2dbc.core.DatabaseClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import rs.nasto.domain.entity.ProfileEntity;
import rs.nasto.domain.repository.CustomProfileRepository;
import rs.nasto.domain.repository.mapper.ProfileRowMapper;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RequiredArgsConstructor
public class CustomProfileRepositoryImpl implements CustomProfileRepository {

    private final DatabaseClient dbClient;
    private final ProfileRowMapper rowMapper;

    @Override
    public Mono<Long> countByFilters(String status, String accountType, String fullName, String taxId, String email) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(p.profile_id) FROM profiles p JOIN profile_details pd ON p.profile_id = pd.profile_id WHERE 1=1 ");

        if (status != null) sql.append(" AND p.state = :status ");
        if (accountType != null) sql.append(" AND p.account_type = :type ");
        if (fullName != null) sql.append(" AND pd.full_name ILIKE :fullName ");
        if (taxId != null) sql.append(" AND pd.tax_id = :taxId "); // ИНН обычно ищут точно
        if (email != null) sql.append(" AND p.email ILIKE :email "); // Email можно искать частично

        DatabaseClient.GenericExecuteSpec spec = dbClient.sql(sql.toString());
        if (status != null) spec = spec.bind("status", status);
        if (accountType != null) spec = spec.bind("type", accountType);
        if (fullName != null) spec = spec.bind("fullName", "%" + fullName + "%");
        if (taxId != null) spec = spec.bind("taxId", taxId);
        if (email != null) spec = spec.bind("email", "%" + email + "%");

        return spec.map((row, meta) -> row.get(0, Long.class)).one();
    }

    @Override
    public Flux<ProfileEntity> findAllFull(String status, String accountType, String fullName, String taxId, String email, Pageable pageable) {
        // Передаем все 6 параметров (5 фильтров + pageable)
        return getFilteredIds(status, accountType, fullName, taxId, email, pageable)
                .collectList()
                .flatMapMany(ids -> {
                    if (ids.isEmpty()) return Flux.empty();

                    String sql = """
                            SELECT\s
                                p.profile_id, p.state, p.account_type, p.created_at, p.updated_at, p.email, p.phone_number,
                                pd.nickname, pd.about_me, pd.status_message, pd.full_name, pd.short_name,\s
                                pd.tax_id, pd.registration_number, pd.activity_code, pd.email as pd_email, pd.phone as pd_phone,
                                pd.legal_form, pd.director_name, pd.owner_name, pd.personal_id,
                                -- Адреса (reg, act, res)
                                reg_a.id as reg_id, reg_a.country_code as reg_country, reg_a.postal_code as reg_postal, reg_a.city as reg_city, reg_a.street as reg_street, reg_a.house_number as reg_house, reg_a.region as reg_region, reg_a.block as reg_block, reg_a.apartment as reg_apt, reg_a.floor as reg_floor, reg_a.entrance as reg_entrance, reg_a.comment as reg_comment,
                                act_a.id as act_id, act_a.country_code as act_country, act_a.postal_code as act_postal, act_a.city as act_city, act_a.street as act_street, act_a.house_number as act_house, act_a.apartment as act_apt,
                                res_a.id as res_id, res_a.country_code as res_country, res_a.city as res_city, res_a.street as res_street,
                                -- Банки
                                bd.id as bd_id, bd.bank_name as bd_bank_name, bd.iban as bd_iban, bd.swift_bic as bd_swift, bd.currency as bd_curr, bd.is_primary as bd_primary,
                                -- Адрес банка
                                ba.id as ba_id, ba.city as ba_city, ba.country_code as ba_country, ba.street as ba_street, ba.house_number as ba_house,
                                -- Изображения
                                img.id as img_id, img.image_url as img_url, img.sort_order as img_sort
                            FROM profiles p
                            JOIN profile_details pd ON p.profile_id = pd.profile_id
                            LEFT JOIN addresses reg_a ON pd.registered_address_id = reg_a.id
                            LEFT JOIN addresses act_a ON pd.actual_address_id = act_a.id
                            LEFT JOIN addresses res_a ON pd.residential_address_id = res_a.id
                            LEFT JOIN banking_details bd ON p.profile_id = bd.profile_id
                            LEFT JOIN addresses ba ON bd.bank_address_id = ba.id
                            LEFT JOIN entity_images img ON p.profile_id = img.owner_id AND img.owner_type = 'PROFILE'
                            WHERE p.profile_id IN (:ids)
                            ORDER BY p.created_at DESC, img.sort_order ASC
                            """;

                    return dbClient.sql(sql)
                            .bind("ids", ids)
                            .fetch()
                            .all()
                            .bufferUntilChanged(row -> row.get("profile_id")) // Группируем строки одного юзера
                            .map(rowMapper::mapFullEntity); // Наш вынесенный маппер
                });
    }

    private Flux<UUID> getFilteredIds(String status, String accountType, String fullName, String taxId, String email, Pageable pageable) {
        StringBuilder sql = new StringBuilder("SELECT p.profile_id FROM profiles p JOIN profile_details pd ON p.profile_id = pd.profile_id WHERE 1=1 ");

        // 1. Фильтры
        if (status != null) sql.append(" AND p.state = :status ");
        if (accountType != null) sql.append(" AND p.account_type = :type ");
        if (fullName != null) sql.append(" AND pd.full_name ILIKE :fullName ");

        // 2. Динамическая сортировка
        if (pageable.getSort().isSorted()) {
            sql.append(" ORDER BY ");
            pageable.getSort().forEach(order -> {
                String property = order.getProperty();
                // Маппим имена полей из API/DTO на колонки БД
                String column = switch (property) {
                    case "fullName" -> "pd.full_name";
                    case "email" -> "p.email";
                    case "status" -> "p.state";
                    case "updatedAt" -> "p.updated_at";
                    default -> "p.created_at"; // по умолчанию дата регистрации
                };
                sql.append(column).append(" ").append(order.getDirection()).append(", ");
            });
            sql.setLength(sql.length() - 2); // Убираем лишнюю запятую и пробел в конце
        } else {
            // Сортировка по умолчанию, если ничего не передано
            sql.append(" ORDER BY p.created_at DESC");
        }

        // 3. Пагинация
        sql.append(" LIMIT :limit OFFSET :offset");

        DatabaseClient.GenericExecuteSpec spec = dbClient.sql(sql.toString())
                .bind("limit", pageable.getPageSize())
                .bind("offset", pageable.getOffset());

        if (status != null) spec = spec.bind("status", status);
        if (accountType != null) spec = spec.bind("type", accountType);
        if (fullName != null) spec = spec.bind("fullName", "%" + fullName + "%");

        return spec.map((row, meta) -> row.get("profile_id", UUID.class)).all();
    }
}
