package com.campustech.hub.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record DuplicateWorkshopRequest(@NotNull @Future LocalDateTime dateTime) {
}
