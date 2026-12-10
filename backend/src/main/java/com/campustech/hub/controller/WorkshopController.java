package com.campustech.hub.controller;

import com.campustech.hub.dto.CreateWorkshopRequest;
import com.campustech.hub.dto.DuplicateWorkshopRequest;
import com.campustech.hub.dto.UpdateWorkshopRequest;
import com.campustech.hub.dto.UpdateWorkshopStatusRequest;
import com.campustech.hub.dto.WorkshopOccupancyResponse;
import com.campustech.hub.dto.WorkshopResponse;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.service.WorkshopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/workshops")
@Tag(name = "Workshops", description = "Manage workshops and mentoring sessions")
@SecurityRequirement(name = "bearerAuth")
public class WorkshopController {
    private final WorkshopService workshopService;

    public WorkshopController(WorkshopService workshopService) {
        this.workshopService = workshopService;
    }

    @Operation(summary = "Create a workshop", description = "Creates a workshop with the initial status PROGRAMADO. Requires the ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Workshop created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid workshop data"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid authentication"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required")
    })
    @PostMapping
    public ResponseEntity<WorkshopResponse> createWorkshop(@Valid @RequestBody CreateWorkshopRequest request) {
        WorkshopResponse response = workshopService.createWorkshop(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @Operation(
            summary = "List workshops",
            description = "Lists workshops with available slots and optional filters by status and category."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Workshops retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid workshop status"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid authentication")
    })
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


    @GetMapping("/occupancy")
    @Operation(summary = "Consultar la ocupación de los talleres",
            description = "Vista de administración ordenada de mayor a menor porcentaje de ocupación.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ocupación por taller"),
            @ApiResponse(responseCode = "403", description = "Se requiere el rol ADMIN")
    })
    public ResponseEntity<List<WorkshopOccupancyResponse>> listOccupancy() {
        return ResponseEntity.ok(workshopService.listOccupancy());
    }

    @Operation(
            summary = "Get a workshop by ID",
            description = "Returns the workshop details and its available slots."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Workshop retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid workshop ID"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid authentication"),
            @ApiResponse(responseCode = "404", description = "Workshop not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<WorkshopResponse> getWorkshopById(@PathVariable("id") Long id){
        WorkshopResponse workshopResponse = workshopService.getWorkshopById(id);
        return ResponseEntity.ok(workshopResponse);

    }


    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar un taller sin datos asociados")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Taller eliminado"),
            @ApiResponse(responseCode = "404", description = "Taller no encontrado"),
            @ApiResponse(responseCode = "409", description = "El taller tiene datos asociados")
    })
    public ResponseEntity<Void> deleteWorkshop(@PathVariable("id") Long id) {
        workshopService.deleteWorkshop(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Update a workshop",
            description = "Updates the workshop details. Requires the ADMIN role."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Workshop updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid workshop ID or data"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid authentication"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required"),
            @ApiResponse(responseCode = "404", description = "Workshop not found"),
            @ApiResponse(responseCode = "409", description = "Maximum capacity cannot be lower than occupied slots")
    })
    @PutMapping("/{id}")
    public ResponseEntity<WorkshopResponse> updateWorkshop(@PathVariable("id") Long id, @Valid @RequestBody UpdateWorkshopRequest request){
        WorkshopResponse workshopResponse = workshopService.updateWorkshop(id, request);
        return ResponseEntity.ok(workshopResponse);
    }


    @PostMapping("/{id}/duplicate")
    @Operation(summary = "Duplicar un taller con una fecha nueva",
            description = "Crea un taller programado con los mismos datos y sin inscripciones.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Taller duplicado"),
            @ApiResponse(responseCode = "400", description = "Fecha ausente o anterior al momento actual"),
            @ApiResponse(responseCode = "403", description = "Se requiere el rol ADMIN"),
            @ApiResponse(responseCode = "404", description = "Taller original no encontrado"),
            @ApiResponse(responseCode = "409", description = "La fecha y hora coinciden con las del original")
    })
    public ResponseEntity<WorkshopResponse> duplicateWorkshop(@PathVariable("id") Long id,
                                                              @Valid @RequestBody DuplicateWorkshopRequest request) {
        WorkshopResponse response = workshopService.duplicateWorkshop(id, request.dateTime());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Update workshop status",
            description = "Updates the status of an existing workshop. Requires the ADMIN role."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Workshop status updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid workshop ID or missing or invalid status"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid authentication"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required"),
            @ApiResponse(responseCode = "404", description = "Workshop not found")
    })
    @PatchMapping("/{id}/status")
    public ResponseEntity<WorkshopResponse> updateWorkshopStatus(@PathVariable("id") Long id, @Valid @RequestBody UpdateWorkshopStatusRequest request){
        WorkshopResponse workshopResponse = workshopService.updateWorkshopStatus(id, request);
        return ResponseEntity.ok(workshopResponse);
    }

}
