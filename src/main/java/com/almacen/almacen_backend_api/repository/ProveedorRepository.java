package com.almacen.almacen_backend_api.repository;

import com.almacen.almacen_backend_api.model.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ProveedorRepository extends JpaRepository<Proveedor, Integer> {

    @Query("SELECT p FROM Proveedor p WHERE " +
            "(:cif IS NULL OR p.cif LIKE %:cif%) AND " +
            "(:nombreEmpresa IS NULL OR LOWER(p.nombreEmpresa) LIKE LOWER(CONCAT('%', :nombreEmpresa, '%'))) AND " +
            "(:activo IS NULL OR p.activo = :activo)")
    List<Proveedor> buscarConFiltros(
            @Param("cif") String cif,
            @Param("nombreEmpresa") String nombreEmpresa,
            @Param("activo") Boolean activo);
}