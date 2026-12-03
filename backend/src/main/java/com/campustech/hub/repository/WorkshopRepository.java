package com.campustech.hub.repository;

import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkshopRepository extends JpaRepository<Workshop, Long> {
    List<Workshop> findByCategory(String category);
    List<Workshop> findByStatus(WorkshopStatus status);

    public List<Workshop> findByStatusAndCategory(WorkshopStatus status, String category);

}
