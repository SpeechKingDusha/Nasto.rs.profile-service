package rs.nasto.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ProfileEventType {
    ACTIVATION("ACTIVATION"),
    VERIFICATION("VERIFICATION"),
    MODERATION("MODERATION"),
    BLOCKED("BLOCKED"),
    REJECTED("BLOCKED"),
    DELETE_ADDRESS("DELETE_ADDRESS"),
    DELETE_BANKING("DELETE_BANKING");

    private final String  eventType;
}
