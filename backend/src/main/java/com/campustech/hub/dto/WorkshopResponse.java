package com.campustech.hub.dto;

import com.campustech.hub.model.WorkshopStatus;
import java.time.LocalDateTime;

public record WorkshopResponse(Long id, WorkshopStatus status, int availableSlots, int maxCapacity,
                               String title,
                               String description,
                               String mentorName,
                               String category,
                               LocalDateTime dateTime) {
}
