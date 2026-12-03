package com.campustech.hub.service;

import com.campustech.hub.dto.CreateWorkshopRequest;
import com.campustech.hub.dto.WorkshopResponse;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.repository.WorkshopRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class WorkshopService {
    private final WorkshopRepository workshopRepository;

    public WorkshopService(WorkshopRepository workshopRepository) {
        this.workshopRepository = workshopRepository;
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

    public WorkshopResponse getWorkshopById(Long id){
        Optional<Workshop> workshopById = workshopRepository.findById(id);
        Workshop workshop = workshopById.orElseThrow(()-> new ResourceNotFoundException("Workshop not found: " + id));
            return toWorkshopResponse(workshop);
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
