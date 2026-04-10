package rs.nasto.domain.model;

import java.util.UUID;

public record ProfileEvent(
        UUID userId,
        AccountType accountType,
        ProfileStatus profileStatus,
        String email,
        String code,
        String phoneNumber,
        SenderType type,
        ProfileEventType eventType
) {
}
