package com.ServerCircuito.model;

import com.ServerCircuito.enums.EstadoCita;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "citas")
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "alumno_id", nullable = false)
    private User alumno;

    @ManyToOne
    @JoinColumn(name = "profesor_id", nullable = false)
    private User profesor;

    @Column(nullable = false)
    private LocalDateTime fechaHoraInicio;

    @Column(nullable = false)
    private LocalDateTime fechaHoraFin;

    @Column(nullable = true)
    private String detalles;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoCita estado; // PENDIENTE, EN_PROCESO, COMPLETADO, CANCELADO

    @OneToOne(mappedBy = "cita")
    private Recibo recibo;

    @OneToMany(mappedBy = "cita")
    private java.util.List<ObservacionInstructor> observaciones;

    @OneToMany(mappedBy = "cita")
    private java.util.List<Asistencia> asistencias;
}
