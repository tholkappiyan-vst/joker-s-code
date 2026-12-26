package com.sodak.platform.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "colleges", uniqueConstraints = @UniqueConstraint(name = "uk_college_domain", columnNames = "domain"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class College {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "college_id")
    private Long collegeId;

    @Column(name = "college_name", nullable = false, length = 255)
    private String collegeName;

    @Column(name = "domain", length = 255, unique = true)
    private String domain;

    @Column(name = "status", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private CollegeStatus status = CollegeStatus.ACTIVE;

    public enum CollegeStatus {
        ACTIVE, INACTIVE
    }
}