package com.campustech.hub.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record CreateWorkshopRequest(@NotBlank @Size(max = 100) String titulo,
                                    @Min(1) int capacidadMaxima,
                                    @NotBlank @Size(max = 500) String descripcion,
                                    @NotBlank @Size(max = 255) String nombreMentor,
                                    @Size(max = 255) @NotBlank String categoria,
                                    @NotNull @Future LocalDateTime fechaHora ) {
}
