package com.ServerCircuito.dto;

import com.ServerCircuito.enums.EstadoCita;
import com.ServerCircuito.model.User; // Import User model
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CitaDto {
    private Long id;
    private Long alumnoId;
    private Long profesorId;
    private User alumno; // Include full User object for alumno
    private User profesor; // Include full User object for profesor
    private LocalDateTime fechaHoraInicio;
    private LocalDateTime fechaHoraFin;
    private String detalles;
    private EstadoCita estado;
    private String receiptCode; // Re-add receiptCode field
}
