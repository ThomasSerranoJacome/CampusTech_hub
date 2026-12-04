package com.campustech.hub.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

public record CreateWorkshopRequest(@NotBlank @Size(max = 100) String title,
                                    @Min(1) int maxCapacity,
                                    @NotBlank @Size(max = 500) String description,
                                    @NotBlank @Size(max = 255) String mentorName,
                                    @Size(max = 255) @NotBlank String category,
                                    @NotNull @Future LocalDateTime dateTime) {
}
