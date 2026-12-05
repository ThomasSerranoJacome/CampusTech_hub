package com.campustech.hub.repository;

import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WorkshopRepository extends JpaRepository<Workshop, Long> {
    List<Workshop> findByCategory(String category);
    List<Workshop> findByStatus(WorkshopStatus status);
    List<Workshop> findByStatusAndCategory(WorkshopStatus status, String category);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select workshop from Workshop workshop where workshop.id = :id")
    Optional<Workshop> findByIdForUpdate(@Param("id") Long id);
}
