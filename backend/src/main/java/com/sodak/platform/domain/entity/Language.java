package com.sodak.platform.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "languages", uniqueConstraints = @UniqueConstraint(name = "uk_judge0_language_id", columnNames = "judge0_language_id"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Language {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "language_id")
    private Long languageId;

    @Column(name = "language_name", nullable = false, length = 80)
    private String languageName;

    @Column(name = "judge0_language_id", nullable = false, unique = true)
    private Integer judge0LanguageId;

    @Column(name = "version", nullable = false, length = 80)
    private String version;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}