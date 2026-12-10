package com.campustech.hub.service;

import com.campustech.hub.dto.RatingRequest;
import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.exception.ResourceNotFoundException;
import com.campustech.hub.model.User;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopRating;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.repository.EnrollmentRepository;
import com.campustech.hub.repository.UserRepository;
import com.campustech.hub.repository.WorkshopRatingRepository;
import com.campustech.hub.repository.WorkshopRepository;
import org.springframework.stereotype.Service;

@Service
public class WorkshopRatingService {
    private final WorkshopRatingRepository ratingRepository;
    private final WorkshopRepository workshopRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;

    public WorkshopRatingService(WorkshopRatingRepository ratingRepository, WorkshopRepository workshopRepository,
                                 EnrollmentRepository enrollmentRepository, UserRepository userRepository) {
        this.ratingRepository = ratingRepository;
        this.workshopRepository = workshopRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
    }

    public void rate(Long workshopId, String email, RatingRequest request) {
        Workshop workshop = workshopRepository.findById(workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("Workshop not found."));
        if (workshop.getStatus() != WorkshopStatus.COMPLETED) {
            throw new BusinessRuleException("Only finished workshops can be rated.");
        }
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        if (!enrollmentRepository.existsByUserIdAndWorkshopId(user.getId(), workshopId)) {
            throw new BusinessRuleException("Only enrolled users can rate this workshop.");
        }
        ratingRepository.save(new WorkshopRating(request.score(), request.comment(), workshop, user));
    }
}
