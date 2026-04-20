package rs.nasto.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum OwnerType {
    USER("USER"),
    BANK("BANK"),
    VENUE("VENUE");

    private final String ownerType;

}
