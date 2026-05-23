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
@Table(name = "observacion_instructor")
public class ObservacionInstructor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Consider linking to User (profesor) and User (alumno) and Cita later
    // private Long profesorId;
    // private Long alumnoId;
    // private Long citaId;

    private String observacion;
    private LocalDateTime fechaCreacion;

    // Getters and Setters are provided by Lombok(
    @ManyToOne
    @JoinColumn(name = "profesor_id")
    private User profesor;

    @ManyToOne
    @JoinColumn(name = "alumno_id")
    private User alumno;

    @ManyToOne
    @JoinColumn(name = "cita_id")
    private Cita cita;
}
