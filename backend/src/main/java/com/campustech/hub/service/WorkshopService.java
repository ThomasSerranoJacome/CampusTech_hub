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

    public WorkshopResponse crearTaller(CreateWorkshopRequest solicitud){
        Workshop taller = new Workshop();

        String tituloDelFormulario = solicitud.titulo();
        taller.setTitulo(tituloDelFormulario);

        int capacidadDelFormulario = solicitud.capacidadMaxima();
        taller.setCapacidadMaxima(capacidadDelFormulario);

        String descripcionDelFormulario = solicitud.descripcion();
        taller.setDescripcion(descripcionDelFormulario);

        String nombreDelMentor = solicitud.nombreMentor();
        taller.setNombreMentor(nombreDelMentor);

        String categoriaDelFormulario = solicitud.categoria();
        taller.setCategoria(categoriaDelFormulario);

        LocalDateTime fechaHoraDelFormulario = solicitud.fechaHora();
        taller.setFechaHora(fechaHoraDelFormulario);

        taller.setEstado(WorkshopStatus.PROGRAMADO);
        Workshop tallerGuardado = workshopRepository.save(taller);
        return new WorkshopResponse(tallerGuardado.getId(),
                tallerGuardado.getEstado(),
                tallerGuardado.getCapacidadMaxima(),
                tallerGuardado.getCapacidadMaxima(),
                tallerGuardado.getTitulo(),
                tallerGuardado.getDescripcion(),
                tallerGuardado.getNombreMentor(),
                tallerGuardado.getCategoria(),
                tallerGuardado.getFechaHora());

    }

}
