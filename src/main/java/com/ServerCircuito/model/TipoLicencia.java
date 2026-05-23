package com.ServerCircuito.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Data
@Entity
@Table(name = "tipo_licencia")
public class TipoLicencia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String codigo; // A, B, C, D, etc.

    @Column(nullable = false)
    private String nombre; // Licencia de Conducción Categoría A

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(nullable = false)
    private Integer edadMinima = 18;

    @Column(nullable = false)
    private Integer horasMinimas; // Horas requeridas para obtener la licencia

    @Column(nullable = false)
    private Double precio;

    @Column(nullable = false)
    private Boolean activo = true;

    // Relación: Una TipoLicencia pertenece a un Rol
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "rol_id", nullable = false)
    private Rol rol;

    // Relación: Una TipoLicencia puede estar en muchos Paquetes (lado inverso)
    @ManyToMany(mappedBy = "licencias", fetch = FetchType.LAZY)
    private List<Paquete> paquetes;

    // Relación: Muchos Usuarios pueden tener esta Licencia (lado inverso)
    @ManyToMany(mappedBy = "licencias", fetch = FetchType.LAZY)
    private List<User> usuarios;

    public TipoLicencia() {
    }

    public TipoLicencia(String codigo, String nombre, Integer horasMinimas, Double precio, Rol rol) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.horasMinimas = horasMinimas;
        this.precio = precio;
        this.rol = rol;
        this.activo = true;
    }
}
