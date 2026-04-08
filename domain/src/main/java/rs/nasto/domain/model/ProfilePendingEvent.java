package rs.nasto.domain.model;

import java.util.UUID;

public record ProfilePendingEvent(
        UUID userId,
        String email,
        String code,
        String phoneNumber,
        SenderType type
) {
}
