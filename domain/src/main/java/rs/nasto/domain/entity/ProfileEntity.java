package rs.nasto.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.ReadOnlyProperty;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import rs.nasto.domain.model.AccountType;
import rs.nasto.domain.model.ProfileStatus;

import java.time.LocalDateTime;
import java.util.UUID;

@Table("profiles")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileEntity implements Persistable<UUID> {
    @Id
    @Column("user_id")
    private UUID userId;
    private ProfileStatus status;
    @Column("account_type")
    private AccountType accountType;
    @Column("admin_comment")
    private String adminComment;
    @ReadOnlyProperty
    @Column("created_at")
    private LocalDateTime createdAt;
    @Column("updated_at")
    private LocalDateTime updatedAt;

    @Transient
    @Builder.Default
    private boolean newEntity = false;

    @Override public UUID getId() { return userId; }
    @Override public boolean isNew() { return newEntity || createdAt == null; }
}
