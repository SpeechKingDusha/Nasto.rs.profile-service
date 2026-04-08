package rs.nasto.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import org.springframework.data.annotation.Transient;
import rs.nasto.domain.model.SenderType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("profiles")
public class ProfileEntity implements Persistable<UUID> {
    @Id
    @Column("profile_id")
    private UUID profileId;

    @Column("state")
    private String state;

    @Column("account_type")
    private String accountType;

    @Column("created_at")
    private LocalDateTime createdAt;

    @Column("updated_at")
    private LocalDateTime updatedAt;

    @Column("email")
    private String email;

    @Column("phone_number")
    private String phoneNumber;

    @Column("sender_type")
    private SenderType senderType;

    @Transient
    private ProfileDetailsEntity details;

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

    @Transient
    @Builder.Default
    private List<ImageEntity> images = new ArrayList<>();
}