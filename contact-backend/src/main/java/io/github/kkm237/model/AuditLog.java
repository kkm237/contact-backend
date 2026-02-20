package io.github.kkm237.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "audits")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog extends BaseEntity {

    @Column(nullable = false, length = 50)
    private String action;

    @Column(name = "entity_type", length = 50)
    private String entityType;

    @Column(name = "entity_id")
    private String entityId;

    @Column(name = "entity_name", length = 100)
    private String entityName;

    @Column(name = "username", length = 50)
    private String username;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    @Column(name = "user_agent", length = 255)
    private String userAgent;

    @Column(name = "details", length = 1000)
    private String details;

    @Enumerated(EnumType.STRING)
    private ActionStatus status;


    public enum ActionStatus {
        SUCCESS, FAILURE, WARNING
    }
}
