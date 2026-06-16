package com.bank.cuenta.service;

import com.bank.cuenta.domain.Movimiento;
import com.bank.cuenta.enums.TipoMovimiento;

import java.time.LocalDateTime;
import java.util.List;

public interface MovimientoService {

    Movimiento registrarMovimiento(Long cuentaId, TipoMovimiento tipoMovimiento,
                                   java.math.BigDecimal valor, String descripcion);


    Movimiento obtenerMovimientoPorId(Long id);

    List<Movimiento> obtenerMovimientosPorCuenta(Long cuentaId);


    List<Movimiento> obtenerMovimientosPorCuentaYFechas(Long cuentaId,
                                                         LocalDateTime fechaInicio,
                                                         LocalDateTime fechaFin);

    List<Movimiento> obtenerUltimosMovimientos(Long cuentaId);
}
