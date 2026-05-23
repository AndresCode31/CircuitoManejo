package com.ServerCircuito.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "vehiculos")
public class Vehiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String marca;
    private String modelo;
    private String placa;
    private int anio;
    private String color;
    private String estado; // E.g., "DISPONIBLE", "EN_MANTENIMIENTO", "ASIGNADO"

    // Getters and Setters are provided by Lombok(
    @ManyToOne
    @JoinColumn(name = "instructor_id")
    private User instructorAsignado;
}
