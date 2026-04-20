package rs.nasto.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum AddressType {
    LEGAL("LEGAL"),
    ACTUAL("ACTUAL"),
    HOME("HOME"),
    WORK("WORK"),
    SHIPPING("SHIPPING"),
    RESIDENTIAL("RESIDENTIAL"),
    REGISTERED("REGISTERED");

    private final String addressType;

}
