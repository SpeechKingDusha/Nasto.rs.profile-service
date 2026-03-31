package rs.nasto.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("banking_details")
public class BankingDetailsEntity implements Persistable<Long> {

    @Id
    @Column("id")
    private Long id;

    @Column("profile_id")
    private UUID profileId;

    @Column("bank_name")
    private String bankName;

    @Column("bank_address_id")
    private Long bankAddressId;

    @Column("iban")
    private String iban;

    @Column("swift_bic")
    private String swiftBic;

    @Column("currency")
    private String currency;

    @Column("account_holder_name")
    private String accountHolderName;

    @Column("intermediary_bank_swift")
    private String intermediaryBankSwift;

    @Column("payment_notes")
    private String paymentNotes;

    @Column("is_primary")
    private Boolean isPrimary;

    @Transient
    private AddressEntity bankAddress;

    @Override
    @Transient
    public boolean isNew() {
        return id == null;
    }
}