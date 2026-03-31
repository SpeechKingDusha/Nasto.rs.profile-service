package rs.nasto.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("entity_images")
public class ImageEntity {
    @Id
    private Long id;

    @Column("owner_id")
    private UUID ownerId;

    @Column("owner_type")
    private String ownerType; // Например, "PROFILE"

    @Column("image_url")
    private String imageUrl;

    @Column("sort_order")
    private Integer sortOrder;

    @CreatedDate
    @Column("created_at")
    private LocalDateTime createdAt;
}
