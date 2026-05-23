package com.ServerCircuito.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Data
@Entity
@Table(name = "roles")
public class Rol {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre; // ADMIN, PROFESOR, ALUMNO, INSTRUCTOR, etc.

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(nullable = false)
    private Boolean activo = true;

    // Relación: Un Rol puede tener muchos Usuarios
    @OneToMany(mappedBy = "rol", cascade = CascadeType.REFRESH, fetch = FetchType.LAZY)
    private List<User> usuarios;

    // Relación: Un Rol puede tener muchas Licencias
    @OneToMany(mappedBy = "rol", cascade = CascadeType.REFRESH, fetch = FetchType.LAZY)
    private List<TipoLicencia> licencias;

    public Rol() {
    }

    public Rol(String nombre, String descripcion) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.activo = true;
    }
}
