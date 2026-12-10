package com.campustech.hub.model;

import jakarta.persistence.*;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "workshop_ratings")
@NoArgsConstructor
public class WorkshopRating {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer score;

    @Column(length = 200)
    private String comment;

    @ManyToOne
    private Workshop workshop;

    @ManyToOne
    private User user;

    public WorkshopRating(Integer score, String comment, Workshop workshop, User user) {
        this.score = score;
        this.comment = comment;
        this.workshop = workshop;
        this.user = user;
    }
}
