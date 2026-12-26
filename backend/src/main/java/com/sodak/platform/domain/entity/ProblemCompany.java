package com.sodak.platform.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "problem_companies", indexes = @Index(name = "idx_problem_companies_company", columnList = "company_id"))
@IdClass(ProblemCompanyId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProblemCompany {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    private Problem problem;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(name = "asked_year")
    private Integer askedYear;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
}