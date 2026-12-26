package com.sodak.platform.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "track_problems",
        uniqueConstraints = @UniqueConstraint(name = "uk_track_order", columnNames = {"track_id", "order_index"}))
@IdClass(TrackProblemId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrackProblem {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "track_id", nullable = false)
    private Track track;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    private Problem problem;

    @Column(name = "order_index", nullable = false)
    private Integer orderIndex;

    @Column(name = "estimated_minutes")
    private Integer estimatedMinutes;

    @OneToMany(mappedBy = "trackProblem", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<TrackProblemLanguage> trackProblemLanguages = new ArrayList<>();
}