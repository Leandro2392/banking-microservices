package com.bank.cuenta.repository;

import com.bank.cuenta.domain.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    List<Movimiento> findByCuentaIdOrderByFechaDesc(Long cuentaId);

    @Query("SELECT m FROM Movimiento m WHERE m.cuenta.id = :cuentaId " +
           "AND m.fecha >= :fechaInicio AND m.fecha <= :fechaFin " +
           "ORDER BY m.fecha ASC")
    List<Movimiento> findByCuentaIdAndFechaBetween(
        @Param("cuentaId") Long cuentaId,
        @Param("fechaInicio") LocalDateTime fechaInicio,
        @Param("fechaFin") LocalDateTime fechaFin
    );

    @Query("SELECT m FROM Movimiento m WHERE m.cuenta.id = :cuentaId " +
           "ORDER BY m.fecha DESC LIMIT 10")
    List<Movimiento> findTop10ByCuentaIdOrderByFechaDesc(@Param("cuentaId") Long cuentaId);

    boolean existsByCuentaId(Long cuentaId);

}
