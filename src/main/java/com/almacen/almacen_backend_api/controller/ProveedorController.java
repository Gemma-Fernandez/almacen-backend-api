package com.almacen.almacen_backend_api.controller;

import com.almacen.almacen_backend_api.exception.RecursoNoEncontradoException;
import com.almacen.almacen_backend_api.model.Proveedor;
import com.almacen.almacen_backend_api.repository.ProveedorRepository;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/proveedores")
public class ProveedorController {

    @Autowired
    private ProveedorRepository proveedorRepository;

    @Autowired
    private Validator validator;

    @GetMapping
    public List<Proveedor> listar(
            @RequestParam(required = false) String cif,
            @RequestParam(required = false) String nombreEmpresa,
            @RequestParam(required = false) Boolean activo) {
        return proveedorRepository.buscarConFiltros(cif, nombreEmpresa, activo);
    }

    @GetMapping("/{id}")
    public Proveedor obtenerPorId(@PathVariable Integer id) {
        return proveedorRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Proveedor no encontrado con id: " + id));
    }

    @PostMapping
    public ResponseEntity<Proveedor> crear(@Valid @RequestBody Proveedor proveedor) {
        proveedor.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(proveedorRepository.save(proveedor));
    }

    @PutMapping("/{id}")
    public Proveedor actualizarCompleto(@PathVariable Integer id, @Valid @RequestBody Proveedor datos) {
        Proveedor existente = proveedorRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Proveedor no encontrado con id: " + id));
        datos.setId(existente.getId());
        return proveedorRepository.save(datos);
    }

    @PatchMapping("/{id}")
    public Proveedor actualizarParcial(@PathVariable Integer id, @RequestBody Map<String, Object> campos) {
        Proveedor existente = proveedorRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Proveedor no encontrado con id: " + id));

        if (campos.containsKey("cif")) existente.setCif((String) campos.get("cif"));
        if (campos.containsKey("nombreEmpresa")) existente.setNombreEmpresa((String) campos.get("nombreEmpresa"));
        if (campos.containsKey("telefono")) existente.setTelefono(campos.get("telefono") != null ? ((Number) campos.get("telefono")).intValue() : null);
        if (campos.containsKey("evaluacionCalidad")) existente.setEvaluacionCalidad(campos.get("evaluacionCalidad") != null ? ((Number) campos.get("evaluacionCalidad")).floatValue() : null);
        if (campos.containsKey("activo")) existente.setActivo((Boolean) campos.get("activo"));

        if (campos.containsKey("fechaInicioContrato")) {
            existente.setFechaInicioContrato(campos.get("fechaInicioContrato") != null ? LocalDate.parse(campos.get("fechaInicioContrato").toString()) : null);
        }
        if (campos.containsKey("direccion")) existente.setDireccion((String) campos.get("direccion"));
        if (campos.containsKey("latitud")) existente.setLatitud(campos.get("latitud") != null ? ((Number) campos.get("latitud")).doubleValue() : null);
        if (campos.containsKey("longitud")) existente.setLongitud(campos.get("longitud") != null ? ((Number) campos.get("longitud")).doubleValue() : null);
        var errores = validator.validate(existente);
        if (!errores.isEmpty()) {
            throw new jakarta.validation.ConstraintViolationException(errores);
        }
        return proveedorRepository.save(existente);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!proveedorRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Proveedor no encontrado con id: " + id);
        }
        proveedorRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/simular-error")
    public ResponseEntity<Void> simularError() {
        throw new RuntimeException("Error interno del servidor simulado para pruebas");
    }
}