package com.campustech.hub.repository;

import com.campustech.hub.model.Workshop;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkshopRepository extends JpaRepository<Workshop, Long> {
    List<Workshop> findByCategoria(String categoria);
}
