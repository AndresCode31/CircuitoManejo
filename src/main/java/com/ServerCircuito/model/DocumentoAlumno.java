package com.ServerCircuito.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import com.ServerCircuito.model.User;

@Entity
@Data
@Table(name = "documentos_alumno")
public class DocumentoAlumno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Consider linking to User (alumno) later
    // private Long alumnoId;

    private String tipoDocumento; // E.g., "DNI", "Licencia de Conducir", "Certificado Medico"
    private String urlDocumento; // Path or URL to the stored document
    private LocalDateTime fechaCarga;
    private String estadoValidacion; // E.g., "PENDIENTE", "VALIDADO", "RECHAZADO"
    private String observacionesValidacion;

    // Getters and Setters are provided by Lombok(
    @ManyToOne
    @JoinColumn(name = "alumno_id")
    private User alumno;
}
