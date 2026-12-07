package com.almacen.almacen_backend_api.controller;

import com.almacen.almacen_backend_api.exception.RecursoNoEncontradoException;
import com.almacen.almacen_backend_api.exception.UbicacionOcupadaException;
import com.almacen.almacen_backend_api.model.Producto;
import com.almacen.almacen_backend_api.model.Ubicacion;
import com.almacen.almacen_backend_api.repository.ProductoRepository;
import com.almacen.almacen_backend_api.repository.UbicacionRepository;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/v1/productos")
public class ProductoController {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private UbicacionRepository ubicacionRepository;

    @Autowired
    private Validator validator;

    @GetMapping
    public List<Producto> listar(
            @RequestParam(required = false) String codigoSKU,
            @RequestParam(required = false) Integer stockMin,
            @RequestParam(required = false) Float precioMax) {
        return productoRepository.buscarConFiltros(codigoSKU, stockMin, precioMax);
    }

    @GetMapping("/{id}")
    public Producto obtenerPorId(@PathVariable Integer id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con id: " + id));
    }

    @PostMapping
    @Transactional
    public ResponseEntity<Producto> crear(@Valid @RequestBody Producto producto) {
        producto.setId(null);
        ocuparUbicacion(producto.getUbicacionId());
        return ResponseEntity.status(HttpStatus.CREATED).body(productoRepository.save(producto));
    }

    @PutMapping("/{id}")
    @Transactional
    public Producto actualizarCompleto(@PathVariable Integer id, @Valid @RequestBody Producto datos) {
        Producto existente = productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con id: " + id));
        cambiarUbicacion(existente.getUbicacionId(), datos.getUbicacionId());
        datos.setId(existente.getId());
        return productoRepository.save(datos);
    }

    @PatchMapping("/{id}")
    @Transactional
    public Producto actualizarParcial(@PathVariable Integer id, @RequestBody Map<String, Object> campos) {
        Producto existente = productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con id: " + id));

        if (campos.containsKey("codigoSKU")) existente.setCodigoSKU((String) campos.get("codigoSKU"));
        if (campos.containsKey("nombre")) existente.setNombre((String) campos.get("nombre"));
        if (campos.containsKey("precio")) existente.setPrecio(campos.get("precio") != null ? ((Number) campos.get("precio")).floatValue() : null);
        if (campos.containsKey("stock")) existente.setStock(campos.get("stock") != null ? ((Number) campos.get("stock")).intValue() : null);
        if (campos.containsKey("fechaAlta")) {
            existente.setFechaAlta(campos.get("fechaAlta") != null ? LocalDate.parse(campos.get("fechaAlta").toString()) : null);
        }
        if (campos.containsKey("ubicacionId")) {
            Integer uId = campos.get("ubicacionId") != null ? ((Number) campos.get("ubicacionId")).intValue() : null;
            cambiarUbicacion(existente.getUbicacionId(), uId);
            if (uId == null) existente.setUbicacion(null);
            else existente.setUbicacionId(uId);
        }
        if (campos.containsKey("proveedorId")) {
            Integer pId = campos.get("proveedorId") != null ? ((Number) campos.get("proveedorId")).intValue() : null;
            if (pId == null) existente.setProveedor(null);
            else existente.setProveedorId(pId);
        }
        if (campos.containsKey("perecedero")) existente.setPerecedero((Boolean) campos.get("perecedero"));

        var errores = validator.validate(existente);
        if (!errores.isEmpty()) {
            throw new jakarta.validation.ConstraintViolationException(errores);
        }
        return productoRepository.save(existente);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con id: " + id));
        liberarUbicacion(producto.getUbicacionId());
        productoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/simular-error")
    public ResponseEntity<Void> simularError() {
        throw new RuntimeException("Error interno del servidor simulado para pruebas");
    }

    // gestión de la ocupación de ubicaciones

    // Marca la ubicación como ocupada
    private void ocuparUbicacion(Integer ubicacionId) {
        if (ubicacionId == null) {
            return;
        }
        Ubicacion ubicacion = ubicacionRepository.findById(ubicacionId).orElse(null);
        if (ubicacion == null) {
            // Id inexistente: lo rechazará la base de datos al guardar (400)
            return;
        }
        if (Boolean.TRUE.equals(ubicacion.getOcupada())) {
            throw new UbicacionOcupadaException(
                    "La ubicación " + ubicacion.getCodigoUbicacion() + " ya está ocupada.");
        }
        ubicacion.setOcupada(true);
        ubicacionRepository.save(ubicacion);
    }

    // Marca la ubicación como libre
    private void liberarUbicacion(Integer ubicacionId) {
        if (ubicacionId == null) {
            return;
        }
        ubicacionRepository.findById(ubicacionId).ifPresent(ubicacion -> {
            ubicacion.setOcupada(false);
            ubicacionRepository.save(ubicacion);
        });
    }

    // Libera la ubicación anterior y ocupa la nueva
    private void cambiarUbicacion(Integer anteriorId, Integer nuevaId) {
        if (Objects.equals(anteriorId, nuevaId)) {
            return;
        }
        liberarUbicacion(anteriorId);
        ocuparUbicacion(nuevaId);
    }
}