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

@Table("doo_details")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DooDetailsEntity implements Persistable<UUID> {
    @Id
    @Column("profile_id")
    private UUID profileId;
    private String zakonskiZastupnik;
    private Double osnovniKapital;

    @Transient
    @Builder.Default
    private boolean newEntity = false;

    @Override public UUID getId() { return profileId; }
    @Override public boolean isNew() { return newEntity; }
}