package com.almacen.almacen_backend_api.controller;

import com.almacen.almacen_backend_api.exception.RecursoNoEncontradoException;
import com.almacen.almacen_backend_api.model.Producto;
import com.almacen.almacen_backend_api.repository.ProductoRepository;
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
@RequestMapping("/api/v1/productos")
public class ProductoController {

    @Autowired
    private ProductoRepository productoRepository;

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
    public ResponseEntity<Producto> crear(@Valid @RequestBody Producto producto) {
        producto.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(productoRepository.save(producto));
    }

    @PutMapping("/{id}")
    public Producto actualizarCompleto(@PathVariable Integer id, @Valid @RequestBody Producto datos) {
        Producto existente = productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con id: " + id));
        datos.setId(existente.getId());
        return productoRepository.save(datos);
    }

    @PatchMapping("/{id}")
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
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!productoRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Producto no encontrado con id: " + id);
        }
        productoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/simular-error")
    public ResponseEntity<Void> simularError() {
        throw new RuntimeException("Error interno del servidor simulado para pruebas");
    }
}
