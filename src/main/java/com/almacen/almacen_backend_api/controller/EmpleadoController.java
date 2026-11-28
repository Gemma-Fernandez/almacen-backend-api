package com.almacen.almacen_backend_api.controller;

import com.almacen.almacen_backend_api.exception.RecursoNoEncontradoException;
import com.almacen.almacen_backend_api.model.Empleado;
import com.almacen.almacen_backend_api.repository.EmpleadoRepository;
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
@RequestMapping("/api/v1/empleados")
public class EmpleadoController {

    @Autowired
    private EmpleadoRepository empleadoRepository;

    @Autowired
    private Validator validator;

    @GetMapping
    public List<Empleado> listar(
            @RequestParam(required = false) String dni,
            @RequestParam(required = false) Boolean turnoNoche,
            @RequestParam(required = false) Float salarioMin) {
        return empleadoRepository.buscarConFiltros(dni, turnoNoche, salarioMin);
    }

    @GetMapping("/{id}")
    public Empleado obtenerPorId(@PathVariable Integer id) {
        return empleadoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empleado no encontrado con id: " + id));
    }

    @PostMapping
    public ResponseEntity<Empleado> crear(@Valid @RequestBody Empleado empleado) {
        empleado.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(empleadoRepository.save(empleado));
    }

    @PutMapping("/{id}")
    public Empleado actualizarCompleto(@PathVariable Integer id, @Valid @RequestBody Empleado datos) {
        Empleado existente = empleadoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empleado no encontrado con id: " + id));
        datos.setId(existente.getId());
        return empleadoRepository.save(datos);
    }

    @PatchMapping("/{id}")
    public Empleado actualizarParcial(@PathVariable Integer id, @RequestBody Map<String, Object> campos) {
        Empleado existente = empleadoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Empleado no encontrado con id: " + id));

        if (campos.containsKey("dni")) existente.setDni((String) campos.get("dni"));
        if (campos.containsKey("nombreCompleto")) existente.setNombreCompleto((String) campos.get("nombreCompleto"));
        if (campos.containsKey("turnoNoche")) existente.setTurnoNoche((Boolean) campos.get("turnoNoche"));
        if (campos.containsKey("salarioBase")) existente.setSalarioBase(campos.get("salarioBase") != null ? ((Number) campos.get("salarioBase")).floatValue() : null);
        if (campos.containsKey("fechaContratacion")) {
            existente.setFechaContratacion(campos.get("fechaContratacion") != null ? LocalDate.parse(campos.get("fechaContratacion").toString()) : null);
        }
        if (campos.containsKey("horasSemanales")) existente.setHorasSemanales(campos.get("horasSemanales") != null ? ((Number) campos.get("horasSemanales")).intValue() : null);


        var errores = validator.validate(existente);
        if (!errores.isEmpty()) {
            throw new jakarta.validation.ConstraintViolationException(errores);
        }
        return empleadoRepository.save(existente);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!empleadoRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Empleado no encontrado con id: " + id);
        }
        empleadoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/simular-error")
    public ResponseEntity<Void> simularError() {
        throw new RuntimeException("Error interno del servidor simulado para pruebas");
    }
}