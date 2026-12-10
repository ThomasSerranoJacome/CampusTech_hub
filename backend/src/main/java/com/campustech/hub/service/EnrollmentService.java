package com.campustech.hub.service;

import com.campustech.hub.dto.EnrollmentAttendeeResponse;
import com.campustech.hub.dto.EnrollmentResponse;
import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.exception.ResourceNotFoundException;
import com.campustech.hub.model.Enrollment;
import com.campustech.hub.model.User;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.repository.EnrollmentRepository;
import com.campustech.hub.repository.WorkshopRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final WorkshopRepository workshopRepository;
    private final EntityManager entityManager;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             WorkshopRepository workshopRepository,
                             EntityManager entityManager) {
        this.enrollmentRepository = enrollmentRepository;
        this.workshopRepository = workshopRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public Enrollment enroll(Long workshopId, Long userId) {
        Workshop workshop = lockScheduledWorkshop(workshopId);

        if (enrollmentRepository.findByUser_IdAndWorkshop_Id(userId, workshopId).isPresent()) {
            throw new BusinessRuleException("The user is already enrolled in this workshop.");
        }

        long occupiedSeats = enrollmentRepository.countByWorkshop_Id(workshopId);
        if (occupiedSeats >= workshop.getMaxCapacity()) {
            throw new BusinessRuleException("The workshop has no seats available.");
        }

        User user = entityManager.find(User.class, userId);
        if (user == null) {
            throw new ResourceNotFoundException("User not found.");
        }

        return enrollmentRepository.save(new Enrollment(user, workshop, Instant.now()));
    }

    @Transactional
    public void cancel(Long workshopId, Long userId) {
        lockScheduledWorkshop(workshopId);

        Enrollment enrollment = enrollmentRepository.findByUser_IdAndWorkshop_Id(userId, workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found."));
        enrollmentRepository.delete(enrollment);
    }

    @Transactional(readOnly = true)
    public Long findAuthenticatedUserId(String email) {
        Long userId = entityManager.createQuery(
                        "select account.id from User account where account.email = :email", Long.class)
                .setParameter("email", email)
                .getSingleResultOrNull();
        if (userId == null) {
            throw new ResourceNotFoundException("User not found.");
        }
        return userId;
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> findMyEnrollments(Long userId) {
        return enrollmentRepository.findAllByUser_Id(userId).stream()
                .map(EnrollmentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EnrollmentAttendeeResponse> findAttendees(Long workshopId) {
        if (!workshopRepository.existsById(workshopId)) {
            throw new ResourceNotFoundException("Workshop not found.");
        }


        return enrollmentRepository.findAllByWorkshop_Id(workshopId).stream()
                .map(enrollment -> {
                    User user = enrollment.getUser();
                    return new EnrollmentAttendeeResponse(enrollment.getId(), workshopId, user.getId(),
                            user.getName(), user.getEmail(), enrollment.getEnrolledAt());
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EnrollmentAttendeeResponse> findAttended(Boolean attended) {
        if (!EnrollmentRepository.existsById(workshopId)) {
            throw new ResourceNotFoundException("Not found.");

        }

        return enrollmentRepository.findAllByWorkshop_Id(workshopId).stream()
                .map(enrollment -> {
                    User user = enrollment.getUser();
                    return new EnrollmentAttendeeResponse(enrollment.getId(), workshopId, user.getId(),
                            user.getName(), user.getEmail(), enrollment.getEnrolledAt());
                })
                .toList();
    }



    private Workshop lockScheduledWorkshop(Long workshopId) {
        Workshop workshop = workshopRepository.findByIdForUpdate(workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("Workshop not found."));
        if (workshop.getStatus() != WorkshopStatus.SCHEDULED) {
            throw new BusinessRuleException("Enrollment changes require a scheduled workshop.");
        }
        return workshop;
    }

    private Enrollment attendedResponse(Boolean attended){
        Enrollment enrollment = enrollmentRepository.
    }
}
