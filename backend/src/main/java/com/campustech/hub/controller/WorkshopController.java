package com.campustech.hub.controller;

import com.campustech.hub.dto.CreateWorkshopRequest;
import com.campustech.hub.dto.UpdateWorkshopRequest;
import com.campustech.hub.dto.UpdateWorkshopStatusRequest;
import com.campustech.hub.dto.WorkshopResponse;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.service.WorkshopService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/workshops")
public class WorkshopController {
    private final WorkshopService workshopService;

    public WorkshopController(WorkshopService workshopService) {
        this.workshopService = workshopService;
    }

    @PostMapping
    public ResponseEntity<WorkshopResponse> createWorkshop(@Valid @RequestBody CreateWorkshopRequest request) {
        WorkshopResponse response = workshopService.createWorkshop(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<WorkshopResponse>> listWorkshops(@RequestParam(name = "status", required = false) String status,
                                                                @RequestParam(name = "category", required = false) String category){
        WorkshopStatus filterStatus = null;
        if (status != null && !status.isBlank()){

            try {
                filterStatus = WorkshopStatus.fromCode(status);
            } catch (IllegalArgumentException exception) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
            }

        }
         List<WorkshopResponse> workshops = workshopService.listWorkshops(filterStatus, category);
                return ResponseEntity.ok(workshops);



    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkshopResponse> getWorkshopById(@PathVariable("id") Long id){
        WorkshopResponse workshopResponse = workshopService.getWorkshopById(id);
        return ResponseEntity.ok(workshopResponse);

    }

    @PutMapping("/{id}")
    public ResponseEntity<WorkshopResponse> updateWorkshop(@PathVariable("id") Long id, @Valid @RequestBody UpdateWorkshopRequest request){
        WorkshopResponse workshopResponse = workshopService.updateWorkshop(id, request);
        return ResponseEntity.ok(workshopResponse);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<WorkshopResponse> updateWorkshopStatus(@PathVariable("id") Long id, @Valid @RequestBody UpdateWorkshopStatusRequest request){
        WorkshopResponse workshopResponse = workshopService.updateWorkshopStatus(id, request);
        return ResponseEntity.ok(workshopResponse);
    }

}
