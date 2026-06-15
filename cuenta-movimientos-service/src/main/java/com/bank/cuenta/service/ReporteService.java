package com.bank.cuenta.service;

import com.bank.cuenta.dto.ReporteEstadoCuentaDTO;

import java.time.LocalDateTime;
import java.util.List;

public interface ReporteService {
    List<ReporteEstadoCuentaDTO> generarReportePorCliente(Long clienteId, LocalDateTime fechaInicio, LocalDateTime fechaFin);
}
