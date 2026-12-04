package com.campustech.hub.dto;

import java.time.Instant;

public record EnrollmentAttendeeResponse(Long id, Long workshopId, Long userId, String userName,
                                         String userEmail, Instant enrolledAt) {
}
