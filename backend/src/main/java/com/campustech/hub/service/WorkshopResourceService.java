package com.campustech.hub.service;

import com.campustech.hub.dto.ResourceRequest;
import com.campustech.hub.dto.ResourceResponse;
import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.exception.ResourceNotFoundException;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopResource;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.repository.WorkshopRepository;
import com.campustech.hub.repository.WorkshopResourceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WorkshopResourceService {
    private final WorkshopResourceRepository resourceRepository;
    private final WorkshopRepository workshopRepository;

    public WorkshopResourceService(WorkshopResourceRepository resourceRepository, WorkshopRepository workshopRepository) {
        this.resourceRepository = resourceRepository;
        this.workshopRepository = workshopRepository;
    }

    @Transactional
    public ResourceResponse addResource(Long workshopId, ResourceRequest request) {
        Workshop workshop = workshopRepository.findByIdForUpdate(workshopId)
                .orElseThrow(() -> new ResourceNotFoundException("Taller no encontrado: " + workshopId));

        if (workshop.getStatus() == WorkshopStatus.CANCELED) {
            throw new BusinessRuleException("No se puede agregar material a un taller cancelado");
        }

        WorkshopResource resource = new WorkshopResource(request.title(), request.resourceUrl(), workshop);
        return toResponse(resourceRepository.save(resource), workshopId);
    }

    @Transactional(readOnly = true)
    public List<ResourceResponse> getResourcesByWorkshop(Long workshopId) {
        if (!workshopRepository.existsById(workshopId)) {
            throw new ResourceNotFoundException("Taller no encontrado: " + workshopId);
        }
        return resourceRepository.findByWorkshopId(workshopId).stream()
                .map(resource -> toResponse(resource, workshopId))
                .toList();
    }

    private ResourceResponse toResponse(WorkshopResource resource, Long workshopId) {
        return new ResourceResponse(resource.getId(), resource.getTitle(), resource.getResourceUrl(), workshopId);
    }
}
