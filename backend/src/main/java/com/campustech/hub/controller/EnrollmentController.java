package com.campustech.hub.controller;

import com.campustech.hub.dto.EnrollmentAttendeeResponse;
import com.campustech.hub.dto.EnrollmentResponse;
import com.campustech.hub.service.EnrollmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Enrollments", description = "Workshop seat reservations and attendee lists")
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
@SecurityRequirement(name = "bearerAuth")
public class EnrollmentController {
    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping("/workshops/{workshopId}/enroll")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Reserve a seat", description = "Enrolls the authenticated user in a scheduled workshop.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Enrollment created"),
            @ApiResponse(responseCode = "400", description = "Invalid workshop ID"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "User role required"),
            @ApiResponse(responseCode = "404", description = "Workshop or user not found"),
            @ApiResponse(responseCode = "409", description = "Workshop unavailable or enrollment already exists")
    })
    public ResponseEntity<EnrollmentResponse> enroll(@PathVariable("workshopId") @Positive Long workshopId,
                                                     @Parameter(hidden = true) Authentication authentication) {
        Long userId = enrollmentService.findAuthenticatedUserId(authentication.getName());
        EnrollmentResponse response = EnrollmentResponse.from(enrollmentService.enroll(workshopId, userId));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/workshops/{workshopId}/enroll")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Cancel a reservation", description = "Releases the authenticated user's seat in a scheduled workshop.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Enrollment canceled"),
            @ApiResponse(responseCode = "400", description = "Invalid workshop ID"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "User role required"),
            @ApiResponse(responseCode = "404", description = "Workshop, user or enrollment not found"),
            @ApiResponse(responseCode = "409", description = "Workshop is no longer scheduled")
    })
    public ResponseEntity<Void> cancel(@PathVariable("workshopId") @Positive Long workshopId,
                                       @Parameter(hidden = true) Authentication authentication) {
        Long userId = enrollmentService.findAuthenticatedUserId(authentication.getName());
        enrollmentService.cancel(workshopId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/enrollments/my")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "List my enrollments", description = "Returns only the authenticated user's enrollments.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Enrollments returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "User role required"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    public List<EnrollmentResponse> findMyEnrollments(@Parameter(hidden = true) Authentication authentication) {
        Long userId = enrollmentService.findAuthenticatedUserId(authentication.getName());
        return enrollmentService.findMyEnrollments(userId);
    }

    @GetMapping("/workshops/{workshopId}/enrollments")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List workshop attendees", description = "Returns the registered users for one workshop.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Attendees returned"),
            @ApiResponse(responseCode = "400", description = "Invalid workshop ID"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Admin role required"),
            @ApiResponse(responseCode = "404", description = "Workshop not found")
    })
    public List<EnrollmentAttendeeResponse> findAttendees(@PathVariable("workshopId") @Positive Long workshopId) {
        return enrollmentService.findAttendees(workshopId);
    }

    @PatchMapping("api/workshops/{workshopId}/enrollments/{userId}/attendance")
    @PreAuthorize("hasRole('ADMIN')")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Attendees returned"),
            @ApiResponse(responseCode = "400", description = "Invalid workshop ID"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "Admin role required"),
            @ApiResponse(responseCode = "404", description = "Not found")
    })
    public List<EnrollmentAttendeeResponse> attendedResponse(@PathVariable("workshopId") Boolean attended){
        return enrollmentService.findAttendees(attended);
    }
}
