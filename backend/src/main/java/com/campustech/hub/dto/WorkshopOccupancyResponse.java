package com.campustech.hub.dto;

import com.campustech.hub.model.WorkshopStatus;

public record WorkshopOccupancyResponse(Long id, String title, WorkshopStatus status, int maxCapacity,
                                        long occupiedSlots, int availableSlots, int occupancyPercentage) {
}
