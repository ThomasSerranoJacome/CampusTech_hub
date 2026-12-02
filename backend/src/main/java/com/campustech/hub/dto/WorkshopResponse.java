package com.campustech.hub.dto;

import com.campustech.hub.model.WorkshopStatus;
import java.time.LocalDateTime;

public record WorkshopResponse(Long id, WorkshopStatus estado, int cuposDisponibles, int capacidadMaxima,
                               String titulo,
                               String descripcion,
                               String nombreMentor,
                               String categoria,
                               LocalDateTime fechaHora) {
}
