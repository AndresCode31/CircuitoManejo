package com.ServerCircuito.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import com.ServerCircuito.model.User;
import com.ServerCircuito.model.Cita;

@Entity
@Data
@Table(name = "asistencia")
public class Asistencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Consider linking to User (alumno) and Cita later
    // private Long alumnoId;
    // private Long citaId;

    private LocalDateTime fechaHoraAsistencia;
    private boolean presente;
    private String observaciones; // Any notes about attendance

    // Getters and Setters are provided by Lombok's @Data
    @ManyToOne
    @JoinColumn(name = "alumno_id")
    private User alumno;

    @ManyToOne
    @JoinColumn(name = "cita_id")
    private Cita cita;
}
