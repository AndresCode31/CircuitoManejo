package com.ServerCircuito.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import com.ServerCircuito.model.User;

@Entity
@Data
@Table(name = "notificaciones")
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Consider linking to User (recipient) later
    // private Long userId;

    private String titulo;
    private String mensaje;
    private LocalDateTime fechaEnvio;
    private boolean leida;
    private String tipoNotificacion; // E.g., "RESERVA_CONFIRMADA", "RECORDATORIO", "ALERTA_DOCUMENTO"

    // Getters and Setters are provided by Lombok(
    @ManyToOne
    @JoinColumn(name = "destinatario_id")
    private User destinatario;
}
