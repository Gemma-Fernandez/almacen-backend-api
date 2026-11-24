package com.almacen.almacen_backend_api.repository;

import com.almacen.almacen_backend_api.model.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface EmpleadoRepository extends JpaRepository<Empleado, Integer> {

    @Query("SELECT e FROM Empleado e WHERE " +
            "(:dni IS NULL OR e.dni LIKE %:dni%) AND " +
            "(:turnoNoche IS NULL OR e.turnoNoche = :turnoNoche) AND " +
            "(:salarioMin IS NULL OR e.salarioBase >= :salarioMin)")
    List<Empleado> buscarConFiltros(
            @Param("dni") String dni,
            @Param("turnoNoche") Boolean turnoNoche,
            @Param("salarioMin") Float salarioMin);
}