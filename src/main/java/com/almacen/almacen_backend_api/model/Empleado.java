package com.almacen.almacen_backend_api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "empleados")
public class Empleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "El DNI es obligatorio")
    @Pattern(regexp = "^[0-9]{8}[A-Z]$", message = "Formato de DNI inválido")
    @Column(unique = true, nullable = false)
    private String dni;

    @NotBlank(message = "El nombre completo es obligatorio")
    @Column(nullable = false)
    private String nombreCompleto;

    private Boolean turnoNoche;

    @DecimalMin(value = "1080.00", message = "El salario base mínimo es 1080.00")
    private Float salarioBase;

    private LocalDate fechaContratacion;
}