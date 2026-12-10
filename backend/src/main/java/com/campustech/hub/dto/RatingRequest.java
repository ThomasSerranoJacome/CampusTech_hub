package com.campustech.hub.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RatingRequest(@NotNull @Min(1) @Max(5) Integer score,
                            @Size(max = 200) String comment) {
}
