package com.bank.cuenta.service;

import com.bank.cuenta.domain.Cuenta;
import com.bank.cuenta.domain.Movimiento;
import com.bank.cuenta.dto.ReporteEstadoCuentaDTO;
import com.bank.cuenta.mapper.CuentaMapper;
import com.bank.cuenta.mapper.MovimientoMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class ReporteServiceImpl implements ReporteService {

    private final CuentaService cuentaService;
    private final MovimientoService movimientoService;
    private final CuentaMapper cuentaMapper;
    private final MovimientoMapper movimientoMapper;

    @Override
    public List<ReporteEstadoCuentaDTO> generarReportePorCliente(Long clienteId,
                                                                   LocalDateTime fechaInicio,
                                                                   LocalDateTime fechaFin) {
        log.info("Generando reporte para cliente ID: {}, Período: {} al {}",
            clienteId, fechaInicio, fechaFin);

        List<Cuenta> cuentas = cuentaService.obtenerCuentasPorCliente(String.valueOf(clienteId));

        if (cuentas.isEmpty()) {
            log.warn("No se encontraron cuentas para el cliente ID: {}", clienteId);
            return new ArrayList<>();
        }

        List<ReporteEstadoCuentaDTO> reportes = cuentas.stream()
            .map(cuenta -> generarReportePorCuenta(cuenta, fechaInicio, fechaFin))
            .collect(Collectors.toList());

        log.info("Reporte generado: {} cuentas procesadas", reportes.size());
        return reportes;
    }

    private ReporteEstadoCuentaDTO generarReportePorCuenta(Cuenta cuenta,
                                                            LocalDateTime fechaInicio,
                                                            LocalDateTime fechaFin) {
        List<Movimiento> movimientos = movimientoService
            .obtenerMovimientosPorCuentaYFechas(cuenta.getId(), fechaInicio, fechaFin);

        BigDecimal totalDebitos = movimientos.stream()
            .filter(Movimiento::esDebito)
            .map(Movimiento::getValor)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCreditos = movimientos.stream()
            .filter(Movimiento::esCredito)
            .map(Movimiento::getValor)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal saldoFinal = cuenta.getSaldo();

        BigDecimal impactoMovimientos = totalCreditos.subtract(totalDebitos);
        BigDecimal saldoInicial = saldoFinal.subtract(impactoMovimientos);

        return ReporteEstadoCuentaDTO.builder()
            .cuenta(cuentaMapper.toResponseDTO(cuenta))
            .fechaInicio(fechaInicio)
            .fechaFin(fechaFin)
            .movimientos(movimientos.stream()
                .map(movimientoMapper::toResponseDTO)
                .collect(Collectors.toList()))
            .saldoInicial(saldoInicial)
            .saldoFinal(saldoFinal)
            .totalDebitos(totalDebitos)
            .totalCreditos(totalCreditos)
            .cantidadMovimientos(movimientos.size())
            .build();
    }
}
