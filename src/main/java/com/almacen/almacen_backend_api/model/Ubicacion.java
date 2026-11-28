package com.almacen.almacen_backend_api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "ubicaciones")
public class Ubicacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "El código de ubicación es obligatorio")
    @Pattern(regexp = "^PAS-[0-9]{2}-[A-Z]$", message = "Formato inválido. Debe ser PAS-00-A")
    @Column(unique = true, nullable = false)
    private String codigoUbicacion;

    @Min(value = 1, message = "El pasillo mínimo es 1")
    @Max(value = 50, message = "El pasillo máximo es 50")
    private Integer pasillo;

    private Float altura;
    @Min(value = 1, message = "La capacidad mínima es 1")
    private Integer capacidadMaxima;

    @NotNull(message = "El estado ocupada es obligatorio")
    @Column(nullable = false)
    private Boolean ocupada;

    private LocalDate fechaUltimaRevision;
}
