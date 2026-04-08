package rs.nasto.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum AccountType {
    USER("USER"),
    ORGANIZATION("ORGANIZATION"),
    SOLE_PROPRIETOR("SOLE_PROPRIETOR");

    private final String  accountType;

}
