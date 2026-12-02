package com.campustech.hub.service;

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
        if (occupiedSeats >= workshop.getCapacidadMaxima()) {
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

    private Workshop lockScheduledWorkshop(Long workshopId) {
        // Take the same workshop lock before reading or changing its enrollments.
        Workshop workshop = workshopRepository.findByIdForUpdate(workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("Workshop not found."));
        if (workshop.getEstado() != WorkshopStatus.PROGRAMADO) {
            throw new BusinessRuleException("Enrollment changes require a scheduled workshop.");
        }
        return workshop;
    }
}
