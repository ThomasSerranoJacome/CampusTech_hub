package com.campustech.hub.dto;


import jakarta.validation.constraints.NotNull;

public record AttendanceRequest(
        @NotNull Boolean attended
)
 {
}
