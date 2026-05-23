package com.ServerCircuito.dto;

import lombok.Data;

@Data
public class ProfileUpdateDto {
    private Long id;
    private String email;
private String nombre;
    private String apellido;
    private String img; // Base64 encoded string of the image
}
