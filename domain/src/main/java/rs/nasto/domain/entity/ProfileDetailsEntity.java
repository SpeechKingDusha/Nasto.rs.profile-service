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

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("profile_details")
public class ProfileDetailsEntity implements Persistable<UUID> {
    @Id
    @Column("profile_id")
    private UUID profileId;

    private String nickname;
    @Column("about_me")
    private String aboutMe;
    @Column("status_message")
    private String statusMessage;
    @Column("full_name")
    private String fullName;
    @Column("short_name")
    private String shortName;
    @Column("tax_id")
    private String taxId;
    @Column("registration_number")
    private String registrationNumber;
    @Column("activity_code")
    private String activityCode;
    private String email;
    private String phone;
    @Column("registered_address_id")
    private Long registeredAddressId;
    @Column("actual_address_id")
    private Long actualAddressId;
    @Column("residential_address_id")
    private Long residentialAddressId;
    @Column("legal_form")
    private String legalForm;
    @Column("director_name")
    private String directorName;
    @Column("owner_name")
    private String ownerName;
    @Column("personal_id")
    private String personalId;

    @Transient
    private List<BankingDetailsEntity> bankingDetails;
    @Transient
    private AddressEntity registeredAddress;
    @Transient
    private AddressEntity actualAddress;
    @Transient
    private AddressEntity residentialAddress;

    @Transient
    @Builder.Default
    private boolean isNew = true;

    @Override
    public UUID getId() {
        return profileId;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }
}