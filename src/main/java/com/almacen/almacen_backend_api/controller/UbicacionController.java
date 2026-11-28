package com.almacen.almacen_backend_api.controller;

import com.almacen.almacen_backend_api.exception.RecursoNoEncontradoException;
import com.almacen.almacen_backend_api.model.Ubicacion;
import com.almacen.almacen_backend_api.repository.UbicacionRepository;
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
@RequestMapping("/api/v1/ubicaciones")
public class UbicacionController {

    @Autowired
    private UbicacionRepository ubicacionRepository;

    @Autowired
    private Validator validator;

    @GetMapping
    public List<Ubicacion> listar(
            @RequestParam(required = false) String codigoUbicacion,
            @RequestParam(required = false) Integer pasillo,
            @RequestParam(required = false) Boolean ocupada) {
        return ubicacionRepository.buscarConFiltros(codigoUbicacion, pasillo, ocupada);
    }

    @GetMapping("/{id}")
    public Ubicacion obtenerPorId(@PathVariable Integer id) {
        return ubicacionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Ubicación no encontrada con id: " + id));
    }

    @PostMapping
    public ResponseEntity<Ubicacion> crear(@Valid @RequestBody Ubicacion ubicacion) {
        ubicacion.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(ubicacionRepository.save(ubicacion));
    }

    @PutMapping("/{id}")
    public Ubicacion actualizarCompleto(@PathVariable Integer id, @Valid @RequestBody Ubicacion datos) {
        Ubicacion existente = ubicacionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Ubicación no encontrada con id: " + id));
        datos.setId(existente.getId());
        return ubicacionRepository.save(datos);
    }

    @PatchMapping("/{id}")
    public Ubicacion actualizarParcial(@PathVariable Integer id, @RequestBody Map<String, Object> campos) {
        Ubicacion existente = ubicacionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Ubicación no encontrada con id: " + id));

        if (campos.containsKey("codigoUbicacion")) existente.setCodigoUbicacion((String) campos.get("codigoUbicacion"));
        if (campos.containsKey("pasillo")) existente.setPasillo(campos.get("pasillo") != null ? ((Number) campos.get("pasillo")).intValue() : null);
        if (campos.containsKey("altura")) existente.setAltura(campos.get("altura") != null ? ((Number) campos.get("altura")).floatValue() : null);
        if (campos.containsKey("ocupada")) existente.setOcupada((Boolean) campos.get("ocupada"));
        if (campos.containsKey("fechaUltimaRevision")) {
            existente.setFechaUltimaRevision(campos.get("fechaUltimaRevision") != null ? LocalDate.parse(campos.get("fechaUltimaRevision").toString()) : null);
        }
        if (campos.containsKey("capacidadMaxima")) existente.setCapacidadMaxima(campos.get("capacidadMaxima") != null ? ((Number) campos.get("capacidadMaxima")).intValue() : null);


        var errores = validator.validate(existente);
        if (!errores.isEmpty()) {
            throw new jakarta.validation.ConstraintViolationException(errores);
        }
        return ubicacionRepository.save(existente);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!ubicacionRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Ubicación no encontrada con id: " + id);
        }
        ubicacionRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/simular-error")
    public ResponseEntity<Void> simularError() {
        throw new RuntimeException("Error interno del servidor simulado para pruebas");
    }
}