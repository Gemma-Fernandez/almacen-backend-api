package com.almacen.almacen_backend_api.repository;

import com.almacen.almacen_backend_api.model.PedidoProveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface PedidoProveedorRepository extends JpaRepository<PedidoProveedor, Integer> {

    @Query("SELECT p FROM PedidoProveedor p WHERE " +
            "(:numeroAlbaran IS NULL OR p.numeroAlbaran LIKE %:numeroAlbaran%) AND " +
            "(:recibido IS NULL OR p.recibido = :recibido) AND " +
            "(:proveedorId IS NULL OR p.proveedor.id = :proveedorId)")
    List<PedidoProveedor> buscarConFiltros(
            @Param("numeroAlbaran") String numeroAlbaran,
            @Param("recibido") Boolean recibido,
            @Param("proveedorId") Integer proveedorId);
}
