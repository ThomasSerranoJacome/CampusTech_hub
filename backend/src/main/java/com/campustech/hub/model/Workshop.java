package com.campustech.hub.model;


import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "workshops")
public class Workshop {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String titulo;

    @Column(nullable = false)
    private int capacidadMaxima;

    @Column(nullable = false, length = 500)
    private String descripcion;

    @Column(nullable = false)
    private String nombreMentor;


    @Column(nullable = false)
    private String categoria;

    @Column(nullable = false)
    private LocalDateTime fechaHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkshopStatus estado;

    public int getCapacidadMaxima() {
        return capacidadMaxima;
    }

    public WorkshopStatus getEstado() {
        return estado;
    }
}
