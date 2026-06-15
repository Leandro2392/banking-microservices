package com.bank.cuenta.controller;

import com.bank.cuenta.dto.ReporteEstadoCuentaDTO;
import com.bank.cuenta.service.ReporteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
@Slf4j
public class ReporteController {

    private final ReporteService reporteService;

    @GetMapping("/estado-cuenta")
    public ResponseEntity<List<ReporteEstadoCuentaDTO>> generarReporteEstadoCuenta(
        @RequestParam Long clienteId,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin
    ) {
        log.info("GET /api/reportes/estado-cuenta - Cliente ID: {}, Período: {} al {}",
            clienteId, fechaInicio, fechaFin);

        LocalDateTime fechaInicioDateTime = fechaInicio.atStartOfDay();
        LocalDateTime fechaFinDateTime = fechaFin.atTime(23, 59, 59);

        List<ReporteEstadoCuentaDTO> reportes = reporteService.generarReportePorCliente(
            clienteId, fechaInicioDateTime, fechaFinDateTime
        );

        return ResponseEntity.ok(reportes);
    }
}
