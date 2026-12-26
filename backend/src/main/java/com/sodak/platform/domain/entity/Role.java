package com.sodak.platform.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "roles", uniqueConstraints = @UniqueConstraint(name = "uk_role_name", columnNames = "role_name"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "role_id")
    private Long roleId;

    @Column(name = "role_name", nullable = false, length = 40)
    @Enumerated(EnumType.STRING)
    private RoleName roleName;

    public enum RoleName {
        CANDIDATE, AUTHOR, ADMIN, SUPERADMIN
    }
}