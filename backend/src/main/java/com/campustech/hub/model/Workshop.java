package com.campustech.hub.model;


import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;

@Entity
@Table(name = "workshops")
@Getter
public class Workshop {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "titulo", nullable = false, length = 100)
    private String title;

    @Column(name = "capacidad_maxima", nullable = false)
    private int maxCapacity;

    @Column(name = "descripcion", nullable = false, length = 500)
    private String description;

    @Column(name = "nombre_mentor", nullable = false)
    private String mentorName;

    @Column(name = "categoria", nullable = false)
    private String category;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime dateTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private WorkshopStatus status;

    public void setTitle(String title) {
        this.title = title;
    }

    public void setMaxCapacity(int maxCapacity) {
        this.maxCapacity = maxCapacity;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setMentorName(String mentorName) {
        this.mentorName = mentorName;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public void setStatus(WorkshopStatus status) {
        this.status = status;
    }
}
