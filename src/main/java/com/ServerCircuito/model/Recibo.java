package com.ServerCircuito.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "recibos")
public class Recibo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "cita_id", referencedColumnName = "id", nullable = false, unique = true)
    private Cita cita;

    @Column(nullable = false, unique = true)
    private String codigoRecibo;

    @Column(nullable = false)
    private LocalDateTime fechaGeneracion;

    // Se pueden añadir más campos aquí si son necesarios, por ejemplo, la ruta al PDF almacenado, el estado del pago, etc.
}
