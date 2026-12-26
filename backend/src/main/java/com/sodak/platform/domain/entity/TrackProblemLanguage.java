package com.sodak.platform.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "track_problem_languages")
@IdClass(TrackProblemLanguageId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrackProblemLanguage {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
            @JoinColumn(name = "track_id", referencedColumnName = "track_id", nullable = false),
            @JoinColumn(name = "problem_id", referencedColumnName = "problem_id", nullable = false)
    })
    private TrackProblem trackProblem;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "language_id", nullable = false)
    private Language language;
}