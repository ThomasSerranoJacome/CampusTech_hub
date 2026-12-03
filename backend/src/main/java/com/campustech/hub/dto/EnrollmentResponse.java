package com.campustech.hub.dto;

import com.campustech.hub.model.Enrollment;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopStatus;

import java.time.Instant;
import java.time.LocalDateTime;

public record EnrollmentResponse(Long id, Long workshopId, String workshopTitle,
                                 WorkshopStatus workshopStatus, LocalDateTime workshopDateTime,
                                 String mentorName, Instant enrolledAt) {
    public static EnrollmentResponse from(Enrollment enrollment) {
        Workshop workshop = enrollment.getWorkshop();
        return new EnrollmentResponse(enrollment.getId(), workshop.getId(), workshop.getTitulo(),
                workshop.getEstado(), workshop.getFechaHora(), workshop.getNombreMentor(),
                enrollment.getEnrolledAt());
    }
}
