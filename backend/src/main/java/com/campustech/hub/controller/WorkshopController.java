package com.campustech.hub.controller;

import com.campustech.hub.dto.CreateWorkshopRequest;
import com.campustech.hub.dto.WorkshopResponse;
import com.campustech.hub.service.WorkshopService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workshops")

public class WorkshopController {
    private final WorkshopService workshopService;

    public WorkshopController(WorkshopService workshopService) {
        this.workshopService = workshopService;
    }

    @PostMapping
    public ResponseEntity<WorkshopResponse> crearTaller(CreateWorkshopRequest solicitud)
}
