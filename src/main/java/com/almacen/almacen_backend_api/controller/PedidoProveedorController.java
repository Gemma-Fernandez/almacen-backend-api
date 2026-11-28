package com.almacen.almacen_backend_api.controller;

import com.almacen.almacen_backend_api.exception.RecursoNoEncontradoException;
import com.almacen.almacen_backend_api.model.PedidoProveedor;
import com.almacen.almacen_backend_api.repository.PedidoProveedorRepository;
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
@RequestMapping("/api/v1/pedidos-proveedor")
public class PedidoProveedorController {

    @Autowired
    private PedidoProveedorRepository pedidoProveedorRepository;

    @Autowired
    private Validator validator;

    @GetMapping
    public List<PedidoProveedor> listar(
            @RequestParam(required = false) String numeroAlbaran,
            @RequestParam(required = false) Boolean recibido,
            @RequestParam(required = false) Integer proveedorId) {
        return pedidoProveedorRepository.buscarConFiltros(numeroAlbaran, recibido, proveedorId);
    }

    @GetMapping("/{id}")
    public PedidoProveedor obtenerPorId(@PathVariable Integer id) {
        return pedidoProveedorRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido a proveedor no encontrado con id: " + id));
    }

    @PostMapping
    public ResponseEntity<PedidoProveedor> crear(@Valid @RequestBody PedidoProveedor pedido) {
        pedido.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoProveedorRepository.save(pedido));
    }

    @PutMapping("/{id}")
    public PedidoProveedor actualizarCompleto(@PathVariable Integer id, @Valid @RequestBody PedidoProveedor datos) {
        PedidoProveedor existente = pedidoProveedorRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido a proveedor no encontrado con id: " + id));
        datos.setId(existente.getId());
        return pedidoProveedorRepository.save(datos);
    }

    @PatchMapping("/{id}")
    public PedidoProveedor actualizarParcial(@PathVariable Integer id, @RequestBody Map<String, Object> campos) {
        PedidoProveedor existente = pedidoProveedorRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido a proveedor no encontrado con id: " + id));

        if (campos.containsKey("numeroAlbaran")) existente.setNumeroAlbaran((String) campos.get("numeroAlbaran"));
        if (campos.containsKey("cantidadUnidades")) existente.setCantidadUnidades(campos.get("cantidadUnidades") != null ? ((Number) campos.get("cantidadUnidades")).intValue() : null);
        if (campos.containsKey("costeTotal")) existente.setCosteTotal(campos.get("costeTotal") != null ? ((Number) campos.get("costeTotal")).floatValue() : null);
        if (campos.containsKey("recibido")) existente.setRecibido((Boolean) campos.get("recibido"));
        if (campos.containsKey("fechaEntregaPrevista")) {
            existente.setFechaEntregaPrevista(campos.get("fechaEntregaPrevista") != null ? LocalDate.parse(campos.get("fechaEntregaPrevista").toString()) : null);
        }
        if (campos.containsKey("proveedorId")) {
            Integer pId = campos.get("proveedorId") != null ? ((Number) campos.get("proveedorId")).intValue() : null;
            if (pId == null) existente.setProveedor(null);
            else existente.setProveedorId(pId);
        }
        if (campos.containsKey("empleadoId")) {
            Integer eId = campos.get("empleadoId") != null ? ((Number) campos.get("empleadoId")).intValue() : null;
            if (eId == null) existente.setEmpleado(null);
            else existente.setEmpleadoId(eId);
        }
        if (campos.containsKey("observaciones")) existente.setObservaciones((String) campos.get("observaciones"));

        var errores = validator.validate(existente);
        if (!errores.isEmpty()) {
            throw new jakarta.validation.ConstraintViolationException(errores);
        }
        return pedidoProveedorRepository.save(existente);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (!pedidoProveedorRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Pedido a proveedor no encontrado con id: " + id);
        }
        pedidoProveedorRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/simular-error")
    public ResponseEntity<Void> simularError() {
        throw new RuntimeException("Error interno del servidor simulado para pruebas");
    }
}