package com.campustech.hub.service;

import com.campustech.hub.dto.CreateWorkshopRequest;
import com.campustech.hub.dto.WorkshopResponse;
import com.campustech.hub.model.Workshop;
import com.campustech.hub.model.WorkshopStatus;
import com.campustech.hub.repository.WorkshopRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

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
}
