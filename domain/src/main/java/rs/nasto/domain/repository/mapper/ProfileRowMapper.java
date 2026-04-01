package rs.nasto.domain.repository.mapper;

import org.springframework.stereotype.Component;
import rs.nasto.domain.entity.*;

import java.time.LocalDateTime;
import java.util.*;

@Component
public class ProfileRowMapper {

    public ProfileEntity mapFullEntity(List<Map<String, Object>> rows) {
        if (rows == null || rows.isEmpty()) return null;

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
                .ownerName((String) first.get("owner_name")) // Добавил
                .personalId((String) first.get("personal_id")) // Добавил
                .isNew(false)
                .build();

        details.setRegisteredAddress(mapAddress(first, "REG_"));
        details.setActualAddress(mapAddress(first, "ACT_"));
        details.setResidentialAddress(mapAddress(first, "RES_"));

        // Списки для вложенных сущностей
        Set<Long> bankIds = new HashSet<>();
        Set<Long> imageIds = new HashSet<>(); // Для фильтрации дублей картинок
        List<BankingDetailsEntity> banks = new ArrayList<>();
        List<ImageEntity> images = new ArrayList<>(); // Список для картинок

        for (Map<String, Object> row : rows) {
            Map<String, Object> r = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
            r.putAll(row);

            // Маппим банки
            Long bId = (Long) r.get("bd_id");
            if (bId != null && bankIds.add(bId)) {
                banks.add(mapBankingDetails(r));
            }

            // Маппим изображения (img_id, img_url, img_sort из SQL)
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

        details.setBankingDetails(banks);
        profile.setDetails(details);
        profile.setImages(images);

        return profile;
    }


    private BankingDetailsEntity mapBankingDetails(Map<String, Object> r) {
        return BankingDetailsEntity.builder()
                .id((Long) r.get("bd_id"))
                .bankName((String) r.get("bd_bank_name"))
                .iban((String) r.get("bd_iban"))
                .swiftBic((String) r.get("bd_swift"))
                .currency((String) r.get("bd_curr"))
                .accountHolderName((String) r.get("bd_holder"))
                .intermediaryBankSwift((String) r.get("bd_inter_swift"))
                .paymentNotes((String) r.get("bd_notes"))
                .isPrimary((Boolean) r.get("bd_primary"))
                .bankAddress(mapAddress(r, "BA_"))
                .build();
    }

    private AddressEntity mapAddress(Map<String, Object> row, String prefix) {
        Object id = row.get(prefix + "ID");
        if (id == null) return null;

        return AddressEntity.builder()
                .id((Long) id)
                .countryCode((String) row.get(prefix + "COUNTRY"))
                .postalCode((String) row.get(prefix + "POSTAL"))
                .region((String) row.get(prefix + "REGION"))
                .city((String) row.get(prefix + "CITY"))
                .street((String) row.get(prefix + "STREET"))
                .houseNumber((String) row.get(prefix + "HOUSE"))
                .block((String) row.get(prefix + "BLOCK"))
                .apartment((String) row.get(prefix + "APT"))
                .floor((Integer) row.get(prefix + "FLOOR"))
                .entrance((String) row.get(prefix + "ENTRANCE"))
                .comment((String) row.get(prefix + "COMMENT"))
                .build();
    }
}
