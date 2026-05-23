package com.ServerCircuito.dto;

import com.ServerCircuito.enums.TipoPaquete;
import lombok.Data;

@Data
public class PaqueteDto {
    private Long id;
    private TipoPaquete tipo;
    private double precio;
    private int horas; // New field for hours
    private String descripcion;
    private String img; // Base64 encoded string of the image
}
