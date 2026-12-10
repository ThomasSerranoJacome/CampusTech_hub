package com.campustech.hub.controller;

import com.campustech.hub.dto.ResourceRequest;
import com.campustech.hub.dto.ResourceResponse;
import com.campustech.hub.service.WorkshopResourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/workshops/{workshopId}/resources")
@Tag(name = "Workshop resources")
@SecurityRequirement(name = "bearerAuth")
public class WorkshopResourceController {
    private final WorkshopResourceService resourceService;

    public WorkshopResourceController(WorkshopResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Agregar material de apoyo a un taller")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Material agregado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Autenticación requerida"),
            @ApiResponse(responseCode = "403", description = "Se requiere el rol ADMIN"),
            @ApiResponse(responseCode = "404", description = "Taller no encontrado"),
            @ApiResponse(responseCode = "409", description = "Taller cancelado")
    })
    public ResponseEntity<ResourceResponse> addResource(@PathVariable("workshopId") Long workshopId,
                                                        @Valid @RequestBody ResourceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(resourceService.addResource(workshopId, request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "Listar materiales de un taller")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Materiales del taller"),
            @ApiResponse(responseCode = "401", description = "Autenticación requerida"),
            @ApiResponse(responseCode = "404", description = "Taller no encontrado")
    })
    public ResponseEntity<List<ResourceResponse>> getResourcesByWorkshop(@PathVariable("workshopId") Long workshopId) {
        return ResponseEntity.ok(resourceService.getResourcesByWorkshop(workshopId));
    }
}
