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
import rs.nasto.domain.model.OwnerType;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("addresses")
public class AddressEntity implements Persistable<Long> {
    @Id
    private Long id;
    private String ownerId;
    private OwnerType ownerType;
    private String addressType;

    @Column("country_code")
    private String countryCode;

    @Column("postal_code")
    private String postalCode;

    private String region;
    private String city;
    private String street;

    @Column("house_number")
    private String houseNumber;

    private String block;
    private String apartment;
    private Integer floor;
    private String entrance;
    private String comment;

    @Override
    @Transient
    public boolean isNew() {
        return id == null;
    }
}