package com.ServerCircuito.model;

import com.ServerCircuito.enums.TipoPaquete;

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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.FetchType;
import jakarta.persistence.CascadeType;
import lombok.Data;

@Entity
@Data
@Table(name = "paquete")
public class Paquete {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private TipoPaquete tipo;
    private double precio;
    private int horas; // New field for hours provided by the package

    @Lob
    private String descripcion;

    @Lob
    @Column(columnDefinition = "longblob")
    private byte[] img;

    @OneToMany(mappedBy = "paquete")
    private java.util.List<Compra> compras;

    @OneToMany(mappedBy = "paquete")
    private java.util.List<ProgresoPaquete> progresos;

    // Relación: Un Paquete puede incluir muchas Licencias (lado propietario)
    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "paquete_licencias",
        joinColumns = @JoinColumn(name = "paquete_id"),
        inverseJoinColumns = @JoinColumn(name = "tipo_licencia_id")
    )
    private java.util.List<TipoLicencia> licencias;

}
