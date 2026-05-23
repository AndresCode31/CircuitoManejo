package com.ServerCircuito.dto;

import com.ServerCircuito.enums.UserRole;
import java.time.LocalDate; // Import LocalDate

import lombok.Data;

@Data
public class UserDto {

    private Long id;
    private String email;
    private String nombre;
    private String apellido;
    private String address;
    private String phone;
    private String documentType;
    private String documentNumber;
    private LocalDate dateOfBirth;
    private String password; // For creating/updating professors
    private UserRole userRole;
    private String img;
    private int horasDisponibles; // New field for available hours
}
