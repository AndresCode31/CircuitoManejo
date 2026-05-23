package com.ServerCircuito.model;

import com.ServerCircuito.enums.UserRole;
import com.ServerCircuito.dto.UserDto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.FetchType;
import jakarta.persistence.CascadeType;
import lombok.Data;

import java.time.LocalDate; // Import LocalDate
import java.util.List;
import java.util.Base64;

@Entity
@Data
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String email;
    private String password;
    private String nombre;
    private String apellido;
    private String address;
    private String phone;
    private String documentType; // DNI or Carnet de Extranjeria
    private String documentNumber;
    private LocalDate dateOfBirth; // Date of Birth field
    private int horasDisponibles;
    @Enumerated(EnumType.STRING)
    private UserRole userRole;

    // Relación: Un User pertenece a un Rol (tabla roles)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "rol_id")
    private Rol rol;

    // Relación: Un User puede tener muchas Licencias (lado propietario)
    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "user_licencias",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "tipo_licencia_id")
    )
    private List<TipoLicencia> licencias;

    @Lob
    @Column(columnDefinition = "longblob")
    private byte[] img;

    // Relaciones JPA para navegación bidireccional (útiles en el diagrama de clases)
    @OneToMany(mappedBy = "alumno")
    private List<Cita> citasComoAlumno;

    @OneToMany(mappedBy = "profesor")
    private List<Cita> citasComoProfesor;

    @OneToMany(mappedBy = "user")
    private List<Compra> compras;

    @OneToMany(mappedBy = "alumno")
    private List<DocumentoAlumno> documentos;

    @OneToMany(mappedBy = "alumno")
    private List<ProgresoPaquete> progresos;

    @OneToMany(mappedBy = "destinatario")
    private List<Notificacion> notificaciones;

    @OneToMany(mappedBy = "alumno")
    private List<Asistencia> asistencias;

    @OneToMany(mappedBy = "alumno")
    private List<ObservacionInstructor> observacionesRecibidas;

    @OneToMany(mappedBy = "instructorAsignado")
    private List<Vehiculo> vehiculosAsignados;

    public void updateFromDto(UserDto userDto) {
        this.setNombre(userDto.getNombre());
        this.setApellido(userDto.getApellido());
        this.setEmail(userDto.getEmail());
        this.setAddress(userDto.getAddress());
        this.setPhone(userDto.getPhone());
        this.setDocumentType(userDto.getDocumentType());
        this.setDocumentNumber(userDto.getDocumentNumber());
        this.setDateOfBirth(userDto.getDateOfBirth());
        if (userDto.getImg() != null && !userDto.getImg().isEmpty()) {
            this.img = Base64.getDecoder().decode(userDto.getImg());
        }
    }
}
