package rs.nasto.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ProfileStatus {
    NEW("NEW"),
    PENDING("PENDING"),
    ACTIVE("ACTIVE"),
    MODERATION("MODERATION"),
    APPROVED("APPROVED"),
    BLOCKED("BLOCKED"),
    DELETED("DELETED"),
    REJECTED("REJECTED");

    private final String profileStatus;
}
