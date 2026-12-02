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

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setCapacidadMaxima(int capacidadMaxima) {
        this.capacidadMaxima = capacidadMaxima;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setNombreMentor(String nombreMentor) {
        this.nombreMentor = nombreMentor;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public void setEstado(WorkshopStatus estado) {
        this.estado = estado;
    }
}
