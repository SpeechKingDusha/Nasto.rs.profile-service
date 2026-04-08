package rs.nasto.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum SenderType {
    EMAIL("EMAIL"),
    MOBILE("MOBILE"),
    VIBER("VIBER"),
    TELEGRAM("VIBER"),
    GOOGLE("VIBER");

    private final String  senderType;
}

