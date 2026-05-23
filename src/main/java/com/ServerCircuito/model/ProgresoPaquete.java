package com.ServerCircuito.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import com.ServerCircuito.model.User;
import com.ServerCircuito.model.Paquete;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;

@Entity
@Data
@Table(name = "progreso_paquete")
public class ProgresoPaquete {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Consider adding fields for linking to User and Paquete later
    // private Long userId;
    // private Long paqueteId;

    private int horasConsumidas;
    private int horasRestantes;
    private LocalDateTime ultimaActualizacion;
    private String estadoProgreso; // E.g., "INICIADO", "EN_PROGRESO", "COMPLETADO"

    @ManyToOne
    @JoinColumn(name = "alumno_id")
    private User alumno;

    @ManyToOne
    @JoinColumn(name = "paquete_id")
    private Paquete paquete;

    // Getters and Setters are provided by Lombok's @Data
}
