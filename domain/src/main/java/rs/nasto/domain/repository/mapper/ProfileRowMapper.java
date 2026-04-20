package rs.nasto.domain.repository.mapper;

import org.springframework.stereotype.Component;
import rs.nasto.domain.entity.*;

import java.time.LocalDateTime;
import java.util.*;

@Component
public class ProfileRowMapper {

    public ProfileEntity mapFullEntity(List<Map<String, Object>> rows) {
        if (rows == null || rows.isEmpty()) return null;

        // Используем TreeMap для игнорирования регистра ключей, как и раньше
        Map<String, Object> first = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        first.putAll(rows.get(0));

        ProfileEntity profile = ProfileEntity.builder()
                .profileId((UUID) first.get("profile_id"))
                .state((String) first.get("state"))
                .accountType((String) first.get("account_type"))
                .createdAt((LocalDateTime) first.get("created_at"))
                .updatedAt((LocalDateTime) first.get("updated_at"))
                .email((String) first.get("email"))
                .phoneNumber((String) first.get("phone_number"))
                .isNew(false)
                .build();

        ProfileDetailsEntity details = ProfileDetailsEntity.builder()
                .profileId(profile.getProfileId())
                .nickname((String) first.get("nickname"))
                .fullName((String) first.get("full_name"))
                .shortName((String) first.get("short_name"))
                .taxId((String) first.get("tax_id"))
                .registrationNumber((String) first.get("registration_number"))
                .activityCode((String) first.get("activity_code"))
                .email((String) first.get("pd_email"))
                .phone((String) first.get("pd_phone"))
                .legalForm((String) first.get("legal_form"))
                .directorName((String) first.get("director_name"))
                .ownerName((String) first.get("owner_name"))
                .personalId((String) first.get("personal_id"))
                // Теперь сохраняем только ID адресов для gRPC
                .registeredAddressId((Long) first.get("registered_address_id"))
                .actualAddressId((Long) first.get("actual_address_id"))
                .residentialAddressId((Long) first.get("residential_address_id"))
                .isNew(false)
                .build();

        // Сбор только изображений (из-за JOIN может быть несколько строк на один профиль)
        Set<Long> imageIds = new HashSet<>();
        List<ImageEntity> images = new ArrayList<>();

        for (Map<String, Object> row : rows) {
            Map<String, Object> r = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
            r.putAll(row);

            Long imgId = (Long) r.get("img_id");
            if (imgId != null && imageIds.add(imgId)) {
                images.add(ImageEntity.builder()
                        .id(imgId)
                        .ownerId(profile.getProfileId())
                        .ownerType("PROFILE")
                        .imageUrl((String) r.get("img_url"))
                        .sortOrder((Integer) r.get("img_sort"))
                        .build());
            }
        }

        profile.setDetails(details);
        profile.setImages(images);

        return profile;
    }
}
