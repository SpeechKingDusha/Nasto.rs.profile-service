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
    REJECTED("BLOCKED");

    private final String  eventType;
}
