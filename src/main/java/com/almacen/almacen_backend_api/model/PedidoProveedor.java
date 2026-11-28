package com.almacen.almacen_backend_api.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Data
@Entity
@Table(name = "pedidos_proveedor")
public class PedidoProveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "El número de albarán es obligatorio")
    @Pattern(regexp = "^ALB-[0-9]{4}-[0-9]{3}$", message = "Formato inválido. Debe ser ALB-2026-001")
    @Column(unique = true, nullable = false)
    private String numeroAlbaran;

    @NotNull(message = "La cantidad de unidades es obligatoria")
    @Min(value = 1, message = "La cantidad mínima es 1")
    @Column(nullable = false)
    private Integer cantidadUnidades;

    @DecimalMin(value = "0.0", message = "El coste total no puede ser negativo")
    private Float costeTotal;

    @Size(max = 255, message = "Las observaciones no pueden superar 255 caracteres")
    private String observaciones;

    private Boolean recibido;

    @NotNull(message = "La fecha de entrega prevista es obligatoria")
    @Column(nullable = false)
    private LocalDate fechaEntregaPrevista;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "proveedor_id")
    private Proveedor proveedor;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "empleado_id")
    private Empleado empleado;

    @JsonProperty("proveedorId")
    public Integer getProveedorId() {
        return proveedor != null ? proveedor.getId() : null;
    }

    @JsonProperty("proveedorId")
    public void setProveedorId(Integer proveedorId) {
        if (proveedorId != null) {
            Proveedor p = new Proveedor();
            p.setId(proveedorId);
            this.proveedor = p;
        }
    }

    @JsonProperty("empleadoId")
    public Integer getEmpleadoId() {
        return empleado != null ? empleado.getId() : null;
    }

    @JsonProperty("empleadoId")
    public void setEmpleadoId(Integer empleadoId) {
        if (empleadoId != null) {
            Empleado e = new Empleado();
            e.setId(empleadoId);
            this.empleado = e;
        }
    }
}