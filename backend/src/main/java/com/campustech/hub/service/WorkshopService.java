package com.campustech.hub.service;

import com.campustech.hub.dto.CreateWorkshopRequest;
import com.campustech.hub.dto.UpdateWorkshopRequest;
import com.campustech.hub.dto.UpdateWorkshopStatusRequest;
import com.campustech.hub.dto.WorkshopOccupancyResponse;
import com.campustech.hub.dto.WorkshopResponse;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.repository.EnrollmentRepository;
import com.campustech.hub.repository.WorkshopRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.campustech.hub.exception.BusinessRuleException;
import com.campustech.hub.exception.ResourceNotFoundException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class WorkshopService {
    private final WorkshopRepository workshopRepository;
    private final EnrollmentRepository enrollmentRepository;

    public WorkshopService(WorkshopRepository workshopRepository, EnrollmentRepository enrollmentRepository) {
        this.workshopRepository = workshopRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public WorkshopResponse createWorkshop(CreateWorkshopRequest request) {
        Workshop workshop = new Workshop();

        String titleFromRequest = request.title();
        workshop.setTitle(titleFromRequest);

        int capacityFromRequest = request.maxCapacity();
        workshop.setMaxCapacity(capacityFromRequest);

        String descriptionFromRequest = request.description();
        workshop.setDescription(descriptionFromRequest);

        String mentorNameFromRequest = request.mentorName();
        workshop.setMentorName(mentorNameFromRequest);

        String categoryFromRequest = request.category();
        workshop.setCategory(categoryFromRequest);

        LocalDateTime dateTimeFromRequest = request.dateTime();
        workshop.setDateTime(dateTimeFromRequest);

        workshop.setStatus(WorkshopStatus.SCHEDULED);
        Workshop savedWorkshop = workshopRepository.save(workshop);
        return new WorkshopResponse(savedWorkshop.getId(),
                savedWorkshop.getStatus(),
                savedWorkshop.getMaxCapacity(),
                savedWorkshop.getMaxCapacity(),
                savedWorkshop.getTitle(),
                savedWorkshop.getDescription(),
                savedWorkshop.getMentorName(),
                savedWorkshop.getCategory(),
                savedWorkshop.getDateTime());
    }

    public List<WorkshopResponse> listWorkshops(WorkshopStatus status, String category){
        boolean hasStatus = status != null;
        boolean hasCategory = category != null && !category.isBlank();

        List<Workshop> workshops;

        if (hasStatus && hasCategory) {
            workshops = workshopRepository.findByStatusAndCategory(status, category);
        } else if (hasStatus) {
            workshops = workshopRepository.findByStatus(status);
        } else if (hasCategory) {
            workshops = workshopRepository.findByCategory(category);
        } else {
            workshops = workshopRepository.findAll();
        }

        List<WorkshopResponse> responses = new ArrayList<>();

        for (Workshop workshop : workshops) {
            responses.add(toWorkshopResponse(workshop));
        }

        return responses;
    }

    @Transactional(readOnly = true)
    public List<WorkshopOccupancyResponse> listOccupancy() {
        List<Workshop> workshops = workshopRepository.findAll();
        Map<Long, Long> occupiedByWorkshop = new HashMap<>();
        for (EnrollmentRepository.WorkshopSeatCount count : enrollmentRepository.countSeatsByWorkshop()) {
            occupiedByWorkshop.put(count.getWorkshopId(), count.getOccupiedSlots());
        }

        return workshops.stream()
                .map(workshop -> {
                    long occupied = occupiedByWorkshop.getOrDefault(workshop.getId(), 0L);
                    int capacity = workshop.getMaxCapacity();
                    int available = (int) Math.max(0L, capacity - occupied);
                    int percentage = capacity > 0 ? (int) Math.round(100.0 * occupied / capacity) : 0;
                    return new WorkshopOccupancyResponse(workshop.getId(), workshop.getTitle(), workshop.getStatus(),
                            capacity, occupied, available, percentage);
                })
                .sorted(Comparator.comparingInt(WorkshopOccupancyResponse::occupancyPercentage).reversed()
                        .thenComparing(WorkshopOccupancyResponse::id))
                .toList();
    }

    public WorkshopResponse getWorkshopById(Long id){
        Optional<Workshop> workshopById = workshopRepository.findById(id);
        Workshop workshop = workshopById.orElseThrow(()-> new ResourceNotFoundException("Workshop not found: " + id));
            return toWorkshopResponse(workshop);
    }

    @Transactional
    public WorkshopResponse duplicateWorkshop(Long id, LocalDateTime dateTime) {
        Workshop original = workshopRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workshop not found: " + id));
        if (original.getDateTime().equals(dateTime)) {
            throw new BusinessRuleException("El taller duplicado requiere una fecha y hora diferentes");
        }
        return createWorkshop(new CreateWorkshopRequest(
                original.getTitle(), original.getMaxCapacity(), original.getDescription(),
                original.getMentorName(), original.getCategory(), dateTime));
    }

    @Transactional
    public WorkshopResponse updateWorkshop(Long id, UpdateWorkshopRequest request){
        Optional<Workshop> workshopById = workshopRepository.findByIdForUpdate(id);
        Workshop workshop = workshopById.orElseThrow(()-> new ResourceNotFoundException("Workshop not found: " + id));
        long occupiedSlots = enrollmentRepository.countByWorkshop_Id(id);

        if (request.maxCapacity() < occupiedSlots){
            throw new BusinessRuleException("Maximum capacity cannot be lower than occupied slots");
        }

        workshop.setTitle(request.title());
        workshop.setMaxCapacity(request.maxCapacity());
        workshop.setDescription(request.description());
        workshop.setMentorName(request.mentorName());
        workshop.setCategory(request.category());
        workshop.setDateTime(request.dateTime());

        return toWorkshopResponse(workshop);


    }

    @Transactional
    public WorkshopResponse updateWorkshopStatus(Long id, UpdateWorkshopStatusRequest request) {
        Optional<Workshop> workshopById = workshopRepository.findByIdForUpdate(id);
        Workshop workshop = workshopById.orElseThrow(() -> new ResourceNotFoundException("Workshop not found: " + id));

        workshop.setStatus(request.status());
        return toWorkshopResponse(workshop);
    }

    @Transactional
    public void deleteWorkshop(Long id) {
        Workshop workshop = workshopRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workshop not found: " + id));
        if (enrollmentRepository.countByWorkshop_Id(id) > 0) {
            throw new BusinessRuleException("No se puede eliminar un taller con inscripciones");
        }
        try {
            workshopRepository.delete(workshop);
            workshopRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new BusinessRuleException("No se puede eliminar un taller con datos asociados");
        }
    }

    private WorkshopResponse toWorkshopResponse(Workshop workshop){
        int maxCapacity = workshop.getMaxCapacity();
        long occupiedSlots = enrollmentRepository.countByWorkshop_Id(workshop.getId());
        int availableSlots = (int) Math.max(0L, maxCapacity - occupiedSlots);

        return new WorkshopResponse(
                workshop.getId(),
                workshop.getStatus(),
                availableSlots,
                maxCapacity,
                workshop.getTitle(),
                workshop.getDescription(),
                workshop.getMentorName(),
                workshop.getCategory(),
                workshop.getDateTime()
        );
    }

}
