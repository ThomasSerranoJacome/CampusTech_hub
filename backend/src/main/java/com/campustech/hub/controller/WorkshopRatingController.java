package com.campustech.hub.controller;

import com.campustech.hub.dto.RatingRequest;
import com.campustech.hub.service.WorkshopRatingService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@SecurityRequirement(name = "bearerAuth")
public class WorkshopRatingController {
    private final WorkshopRatingService ratingService;

    public WorkshopRatingController(WorkshopRatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping("/api/workshops/{workshopId}/ratings")
    @PreAuthorize("hasRole('USER')")
    @ResponseStatus(HttpStatus.CREATED)
    public void rate(@PathVariable("workshopId") Long workshopId, @Valid @RequestBody RatingRequest request,
                     Authentication authentication) {
        ratingService.rate(workshopId, authentication.getName(), request);
    }
}
