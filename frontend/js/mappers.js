// Traducción entre los DTO del backend y los objetos que usa la interfaz.
// Si el equipo cambia los nombres de los campos de los records Java,
// solo hay que ajustar este archivo.

const unwrapList = (data) => (Array.isArray(data) ? data : data?.content ?? []);

export function toWorkshop(dto) {
  const maxCapacity = Number(dto.maxCapacity ?? dto.capacidadMaxima ?? dto.capacity ?? 0);
  const reportedAvailable = dto.availableSlots ?? dto.cuposDisponibles;
  // WorkshopResponse solo trae availableSlots: los ocupados se deducen de la capacidad.
  const occupiedSlots = Number(
    dto.occupiedSlots ?? dto.cuposOcupados ?? dto.enrolledCount
      ?? (reportedAvailable != null ? maxCapacity - reportedAvailable : 0),
  );
  const availableSlots = Number(reportedAvailable ?? maxCapacity - occupiedSlots);

  return {
    id: dto.id,
    title: dto.title ?? dto.titulo ?? '',
    description: dto.description ?? dto.descripcion ?? '',
    mentorName: dto.mentorName ?? dto.mentor ?? dto.nombreMentor ?? '',
    category: dto.category ?? dto.categoria ?? '',
    dateTime: dto.dateTime ?? dto.fechaHora ?? dto.date ?? null,
    maxCapacity,
    occupiedSlots,
    availableSlots: Math.max(0, availableSlots),
    status: dto.status ?? dto.estado ?? 'PROGRAMADO',
  };
}

export const toWorkshopList = (data) => unwrapList(data).map(toWorkshop);

// Cuerpo para POST /api/workshops y PUT /api/workshops/{id}
export function toWorkshopPayload(form) {
  return {
    title: form.title.trim(),
    description: form.description.trim(),
    mentorName: form.mentorName.trim(),
    category: form.category.trim(),
    dateTime: form.dateTime.length === 16 ? `${form.dateTime}:00` : form.dateTime, // LocalDateTime ISO
    maxCapacity: Number(form.maxCapacity),
    ...(form.status ? { status: form.status } : {}),
  };
}

export function toEnrollment(dto) {
  const workshop = dto.workshop ?? {};
  const user = dto.user ?? {};
  return {
    id: dto.id,
    workshopId: dto.workshopId ?? workshop.id,
    workshopTitle: dto.workshopTitle ?? workshop.title ?? workshop.titulo ?? '',
    workshopStatus: dto.workshopStatus ?? workshop.status ?? workshop.estado ?? null,
    workshopDateTime: dto.workshopDateTime ?? workshop.dateTime ?? workshop.fechaHora ?? null,
    mentorName: dto.mentorName ?? workshop.mentorName ?? '',
    userName: dto.userName ?? user.name ?? user.nombre ?? '',
    userEmail: dto.userEmail ?? user.email ?? '',
    enrolledAt: dto.enrolledAt ?? dto.enrollmentDate ?? dto.fechaInscripcion ?? null,
  };
}

export const toEnrollmentList = (data) => unwrapList(data).map(toEnrollment);
