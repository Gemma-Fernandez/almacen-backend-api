package com.almacen.almacen_backend_api.repository;

import com.almacen.almacen_backend_api.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    @Query("SELECT p FROM Producto p WHERE " +
            "(:codigoSKU IS NULL OR p.codigoSKU LIKE %:codigoSKU%) AND " +
            "(:stockMin IS NULL OR p.stock >= :stockMin) AND " +
            "(:precioMax IS NULL OR p.precio <= :precioMax)")
    List<Producto> buscarConFiltros(
            @Param("codigoSKU") String codigoSKU,
            @Param("stockMin") Integer stockMin,
            @Param("precioMax") Float precioMax);
}
