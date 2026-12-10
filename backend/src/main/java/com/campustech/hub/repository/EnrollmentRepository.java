package com.campustech.hub.repository;

import com.campustech.hub.model.Enrollment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    Optional<Enrollment> findByUser_IdAndWorkshop_Id(Long userId, Long workshopId);

    long countByWorkshop_Id(Long workshopId);

    boolean existsByUserIdAndWorkshopId(Long userId, Long workshopId);

    @EntityGraph(attributePaths = "workshop")
    List<Enrollment> findAllByUser_Id(Long userId);

    @EntityGraph(attributePaths = "user")
    List<Enrollment> findAllByWorkshop_Id(Long workshopId);
}
