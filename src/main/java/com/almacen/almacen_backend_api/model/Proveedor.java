package com.almacen.almacen_backend_api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "proveedores")
public class Proveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "El CIF es obligatorio")
    @Pattern(regexp = "^[A-Z][0-9]{8}$", message = "Formato de CIF inválido")
    @Column(unique = true, nullable = false)
    private String cif;

    @NotBlank(message = "El nombre de la empresa es obligatorio")
    @Column(nullable = false)
    private String nombreEmpresa;

    private Integer telefono;

    @DecimalMin(value = "0.0", message = "La evaluación mínima es 0.0")
    @DecimalMax(value = "5.0", message = "La evaluación máxima es 5.0")
    private Float evaluacionCalidad;

    private Boolean activo;
    private LocalDate fechaInicioContrato;
}