package com.almacen.almacen_backend_api.repository;

import com.almacen.almacen_backend_api.model.Ubicacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface UbicacionRepository extends JpaRepository<Ubicacion, Integer> {

    @Query("SELECT u FROM Ubicacion u WHERE " +
            "(:codigoUbicacion IS NULL OR u.codigoUbicacion LIKE %:codigoUbicacion%) AND " +
            "(:pasillo IS NULL OR u.pasillo = :pasillo) AND " +
            "(:ocupada IS NULL OR u.ocupada = :ocupada)")
    List<Ubicacion> buscarConFiltros(
            @Param("codigoUbicacion") String codigoUbicacion,
            @Param("pasillo") Integer pasillo,
            @Param("ocupada") Boolean ocupada);
}
