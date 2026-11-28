package com.almacen.almacen_backend_api.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "El código SKU es obligatorio")
    @Pattern(regexp = "^PROD-[0-9]{5}$", message = "Formato inválido. Debe ser PROD-00000")
    @Column(unique = true, nullable = false)
    private String codigoSKU;

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Column(nullable = false)
    private String nombre;

    @DecimalMin(value = "0.01", message = "El precio mínimo es 0.01")
    private Float precio;

    @Min(value = 0, message = "El stock no puede ser negativo")
    private Integer stock;

    private Boolean perecedero;

    @NotNull(message = "La fecha de alta es obligatoria")
    @Column(nullable = false)
    private LocalDate fechaAlta;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "ubicacion_id")
    private Ubicacion ubicacion;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "proveedor_id")
    private Proveedor proveedor;

    // Métodos auxiliares para mantener compatibilidad con ubicacionId y proveedorId del JSON OpenAPI
    @JsonProperty("ubicacionId")
    public Integer getUbicacionId() {
        return ubicacion != null ? ubicacion.getId() : null;
    }

    @JsonProperty("ubicacionId")
    public void setUbicacionId(Integer ubicacionId) {
        if (ubicacionId != null) {
            Ubicacion u = new Ubicacion();
            u.setId(ubicacionId);
            this.ubicacion = u;
        }
    }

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
}
